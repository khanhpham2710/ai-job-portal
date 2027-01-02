/* eslint-disable @typescript-eslint/no-unsafe-member-access */
/* eslint-disable @typescript-eslint/no-unsafe-argument */
/* eslint-disable @typescript-eslint/no-explicit-any */
/* eslint-disable @typescript-eslint/no-unsafe-assignment */
import type { TFilterCondition } from "./query-builder";
import type {
  TResponse,
  TErrorResponse,
  TSuccessResponse,
  PaginationResponse,
} from "@/entities/common";

import QueryBuilder from "./query-builder";

const BASE_URL = process.env.NEXT_PUBLIC_API_URL;

// 401 từ các endpoint này là sai thông tin đăng nhập, không phải hết phiên
const AUTH_ENDPOINTS = ["/auth/login", "/auth/register", "/auth/refresh"];

type HttpMethod = "GET" | "POST" | "PUT" | "PATCH" | "DELETE";

type RequestOptions = {
  method?: HttpMethod;
  body?: unknown;
  headers?: HeadersInit;
  extendUrl?: string;
};

export class ApiError extends Error {
  constructor(
    public status: number,
    message: string,
    public data?: unknown
  ) {
    super(message);
    this.name = "ApiError";
  }
}

const tokenStorage = {
  getAccessToken: (): string | null => {
    if (typeof window === "undefined") return null;

    return localStorage.getItem("accessToken");
  },

  getRefreshToken: (): string | null => {
    if (typeof window === "undefined") return null;

    return localStorage.getItem("refreshToken");
  },

  setTokens: (accessToken: string, refreshToken?: string): void => {
    localStorage.setItem("accessToken", accessToken);

    if (refreshToken) {
      localStorage.setItem("refreshToken", refreshToken);
    }
  },

  clear: (): void => {
    if (typeof window === "undefined") return;

    localStorage.removeItem("accessToken");
    localStorage.removeItem("refreshToken");
  },
};

// ==========================================
// HELPERS
// ==========================================

export const normalizeUrl = (url: string, extendUrl: string) => {
  const normalizedUrl = url.endsWith("/") ? url.slice(0, -1) : url;
  const urlObject = new URL(normalizedUrl, window.location.origin);
  if (extendUrl.startsWith("?")) {
    const additionalParams = new URLSearchParams(extendUrl);

    additionalParams.forEach((value, key) => {
      urlObject.searchParams.append(key, value);
    });
  } else {
    const normalizedExtendUrl =
      extendUrl.startsWith("/") || extendUrl === "" ? extendUrl : `/${extendUrl}`;

    urlObject.pathname += normalizedExtendUrl;
  }

  return `${urlObject.pathname}${urlObject.search}`;
};

const buildUrl = (endpoint: string, extendUrl?: string): string =>
  extendUrl ? normalizeUrl(endpoint, extendUrl) : endpoint;

async function handleResponse<T>(response: Response): Promise<T> {
  if (response.status === 204) {
    return undefined as T;
  }

  const contentType = response.headers.get("content-type");

  const data: unknown = contentType?.includes("application/json")
    ? await response.json()
    : await response.text();

  if (!response.ok) {
    let message = response.statusText || "Request failed";

    if (
      typeof data === "object" &&
      data !== null &&
      "message" in data &&
      typeof data.message === "string"
    ) {
      // eslint-disable-next-line prefer-destructuring
      message = data.message;
    }

    throw new ApiError(response.status, message, data);
  }

  return data as T;
}

function toErrorResponse(error: unknown, path: string): TErrorResponse {
  const body =
    error instanceof ApiError && typeof error.data === "object" && error.data !== null
      ? (error.data as Partial<TErrorResponse>)
      : {};

  return {
    timestamp: body.timestamp ?? new Date().toISOString(),
    path: body.path ?? path,
    message: body.message ?? (error instanceof Error ? error.message : "Request failed"),
  };
}

// ==========================================
// REFRESH TOKEN
// ==========================================

let refreshPromise: Promise<boolean> | null = null;

async function requestNewTokens(): Promise<boolean> {
  try {
    const refreshToken = tokenStorage.getRefreshToken();

    if (!refreshToken || !BASE_URL) {
      return false;
    }

    const response = await fetch(`${BASE_URL}/auth/refresh`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      credentials: "include",
      body: JSON.stringify({ refreshToken }),
    });

    if (!response.ok) {
      return false;
    }

    const json = await response.json();
    const data = json?.result ?? json;

    if (typeof data?.accessToken !== "string") {
      return false;
    }

    tokenStorage.setTokens(
      data.accessToken,
      typeof data.refreshToken === "string" ? data.refreshToken : undefined
    );

    return true;
  } catch {
    return false;
  }
}

function refreshAccessToken(): Promise<boolean> {
  refreshPromise ??= requestNewTokens().finally(() => {
    refreshPromise = null;
  });

  return refreshPromise;
}

// ==========================================
// CLIENT
// ==========================================

async function send<T>(
  endpoint: string,
  options: RequestOptions = {}
): Promise<TSuccessResponse<T>> {
  if (!BASE_URL) {
    throw new Error("NEXT_PUBLIC_API_URL is not configured");
  }

  const url = buildUrl(endpoint, options.extendUrl);

  const request = (): Promise<Response> => {
    const token = tokenStorage.getAccessToken();
    const headers = new Headers(options.headers);
    const isFormData = options.body instanceof FormData;

    if (options.body !== undefined && !isFormData && !headers.has("Content-Type")) {
      headers.set("Content-Type", "application/json");
    }

    if (token) {
      headers.set("Authorization", `Bearer ${token}`);
    }

    return fetch(`${BASE_URL}${url}`, {
      method: options.method ?? "GET",
      headers,
      credentials: "include",
      body: isFormData
        ? (options.body as FormData)
        : options.body !== undefined
          ? JSON.stringify(options.body)
          : undefined,
    });
  };

  const isAuthEndpoint = AUTH_ENDPOINTS.some((path) => endpoint.includes(path));

  let response = await request();

  if (response.status === 401 && !isAuthEndpoint) {
    const refreshed = await refreshAccessToken();

    if (!refreshed) {
      tokenStorage.clear();

      if (typeof window !== "undefined") {
        window.location.href = "/login";
      }

      throw new ApiError(401, "Session expired");
    }

    response = await request();
  }

  return handleResponse<TSuccessResponse<T>>(response);
}

async function sendAndUnwrap<T>(endpoint: string): Promise<T> {
  const response = await send<T>(endpoint);

  if (response?.isSuccess === false) {
    throw new ApiError(200, "Request failed", response);
  }

  return response as T;
}

// Không throw, trả về TResponse<T>
export async function apiClient<T>(
  endpoint: string,
  options: RequestOptions = {}
): Promise<TResponse<T>> {
  try {
    const data = await send<T>(endpoint, options);

    return { status: "success", data };
  } catch (error) {
    return {
      status: "failed",
      data: toErrorResponse(error, buildUrl(endpoint, options.extendUrl)),
    };
  }
}

export class REQUEST {
  static get<T>(endpoint: string) {
    return sendAndUnwrap<TSuccessResponse<T>>(endpoint);
  }

  static getList<T>(
    endpoint: string,
    config?: {
      params: Record<string, any>;
      filterConditions: TFilterCondition<string>[];
    }
  ) {
    const url = QueryBuilder.buildQuery({
      baseUrl: endpoint,
      params: config?.params ?? {},
      filterConditions: config?.filterConditions ?? [],
    });

    return sendAndUnwrap<PaginationResponse<T>>(url);
  }

  static trigger<TReq = unknown, TRes = unknown>(endpoint: string, method: HttpMethod) {
    return (body: TReq) => apiClient<TRes>(endpoint, { method, body });
  }
}

export type TResponse<T> =
  { status: "success"; data: TSuccessResponse<T> } | { status: "failed"; data: TErrorResponse };

export type TSuccessResponse<T> = {
  isSuccess: boolean;
  result: T;
};

export type PaginationResponse<T> = {
  page: number;
  pageSize: number;
  totalPage: number;
  totalCount: number;
  data: T[];
};

export type TErrorResponse = {
  timestamp: string;
  path: string;
  message: string;
};

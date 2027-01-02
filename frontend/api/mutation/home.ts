import { REQUEST } from "../apiClient";
import { endpoints } from "../endpoint";

export const useUpdateHome = REQUEST.trigger<string, { field: string }>(endpoints.home, "PUT");

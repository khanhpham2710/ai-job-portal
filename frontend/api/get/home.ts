import { REQUEST } from "../apiClient";
import { endpoints } from "../endpoint";

export const useGetHome = REQUEST.get<string>(endpoints.home);

export const useGetPaginationHome = REQUEST.getList<string>(endpoints.home + "/pagination");

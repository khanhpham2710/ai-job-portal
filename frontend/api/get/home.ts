import { EFilterOperator } from "@/types/enum/query-builder.enum";

import { REQUEST } from "../apiClient";
import { endpoints } from "../endpoint";

export const getHome = () => REQUEST.get<string>(endpoints.home);

// eslint-disable-next-line @typescript-eslint/no-explicit-any
export const getPagination = (params: Record<string, any>) =>
  REQUEST.getList<string>(endpoints.home + "/pagination", {
    params,
    filterConditions: [
      {
        field: "field",
        operator: EFilterOperator.EQUAL,
      },
    ],
  });

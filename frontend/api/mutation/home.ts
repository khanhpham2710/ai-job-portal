import { REQUEST } from "../apiClient";
import { endpoints } from "../endpoint";

export const updateHome = REQUEST.trigger<{ field: string }, string>(endpoints.home, "PUT");

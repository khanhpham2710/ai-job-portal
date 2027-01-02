import { endpoints } from "../endpoint";
import { apiClient } from "../apiClient";

export const login = apiClient(endpoints.login, {
  method: "POST",
});

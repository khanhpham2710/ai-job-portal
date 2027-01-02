import type { TLoginResponse } from "@/entities/auth";
import type { TLoginSchema } from "@/views/Auth/authSchemas";

import { REQUEST } from "../apiClient";
import { endpoints } from "../endpoint";

export const useLogin = REQUEST.trigger<TLoginResponse, TLoginSchema>(endpoints.login, "POST");

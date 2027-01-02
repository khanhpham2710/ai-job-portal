import type { TUser } from "./user";

export type TLoginResponse = {
  refreshToken?: string;
  tokenType: string;
  accessToken?: string;
  user: TUser;
  expiresIn?: string;
  refreshTokenExpiresIn?: string;
  mfaToken?: string;
  mfaRequired?: boolean;
  mfaVerified?: boolean;
};

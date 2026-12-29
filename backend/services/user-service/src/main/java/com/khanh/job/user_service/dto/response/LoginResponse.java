package com.khanh.job.user_service.dto.response;

import com.khanh.job.dto.response.user.UserResponse;
import lombok.*;
import org.jspecify.annotations.Nullable;

@Builder
@Data
@AllArgsConstructor
public class LoginResponse {
    private @Nullable String refreshToken;
    private String tokenType;
    private @Nullable String accessToken;
    private @Nullable UserResponse user;
    private @Nullable String expiresIn;
    private @Nullable String refreshTokenExpiresIn;
    private String mfaToken;
    private boolean mfaRequired;
    private boolean mfaVerified;
}

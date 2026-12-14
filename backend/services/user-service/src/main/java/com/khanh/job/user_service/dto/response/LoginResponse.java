package com.khanh.job.user_service.dto.response;

import com.khanh.job.dto.response.user.UserResponse;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class LoginResponse {
    private final String refreshToken;
    private final String tokenType;
    private final String accessToken;
    private final UserResponse user;
    private final String expiresIn;
    private final String refreshTokenExpiresIn;
}

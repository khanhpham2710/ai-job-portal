package com.khanh.job.user_service.dto.response;

import com.khanh.job.dto.response.user.UserResponse;
import lombok.*;

@Builder
@Data
@AllArgsConstructor
public class LoginResponse {
    private String refreshToken;
    private String tokenType;
    private String accessToken;
    private UserResponse user;
    private String expiresIn;
    private String refreshTokenExpiresIn;
}

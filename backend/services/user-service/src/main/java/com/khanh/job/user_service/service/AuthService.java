package com.khanh.job.user_service.service;

import com.khanh.job.user_service.dto.request.LoginRequest;
import com.khanh.job.user_service.dto.request.SignupRequest;
import com.khanh.job.user_service.dto.response.AuthResponse;
import com.khanh.job.user_service.dto.response.LoginResponse;
import org.jspecify.annotations.NonNull;

public interface AuthService {
    AuthResponse signup(SignupRequest req);

    LoginResponse login(LoginRequest req, String deviceInfo, String ipAddress);

    LoginResponse refresh(@NonNull String refreshToken);

    void logout(String refreshToken);

    void logoutAll();
}

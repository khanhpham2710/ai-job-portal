package com.khanh.job.user_service.service;

import com.khanh.job.user_service.dto.request.AuthRequests.*;
import com.khanh.job.user_service.dto.response.AuthResponse;
import com.khanh.job.user_service.dto.response.LoginResponse;
import jakarta.validation.Valid;
import org.jspecify.annotations.NonNull;

public interface AuthService {
    AuthResponse signup(SignupRequest req);

    LoginResponse login(LoginRequest req, String deviceInfo, String ipAddress);

    LoginResponse refresh(@NonNull String refreshToken);

    void logout(String refreshToken);

    void logoutAll();

    String verifyEmail(@Valid VerifyEmailRequest request);

    String resendOtp(@Valid ResendOtpRequest request);

    String forgotPassword(@Valid ForgotPasswordRequest request);

    String resetPassword(@Valid ResetPasswordRequest request);
}

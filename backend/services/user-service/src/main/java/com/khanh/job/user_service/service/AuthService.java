package com.khanh.job.user_service.service;

import com.khanh.job.user_service.dto.request.AuthRequests.*;
import com.khanh.job.user_service.dto.request.MfaRequest;
import com.khanh.job.user_service.dto.response.AuthResponse;
import com.khanh.job.user_service.dto.response.LoginResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.NonNull;
import org.springframework.security.oauth2.core.user.OAuth2User;

public interface AuthService {
    AuthResponse signup(SignupRequest req);

    LoginResponse login(LoginRequest req);

    LoginResponse refresh(@NonNull String refreshToken);

    void logout(String refreshToken);

    void logoutAll();

    String verifyEmail(@Valid VerifyEmailRequest request);

    String resendOtp(@Valid ResendOtpRequest request);

    String forgotPassword(@Valid ForgotPasswordRequest request);

    String resetPassword(@Valid ResetPasswordRequest request);

    LoginResponse loginOAuth2(String provider, OAuth2User principal);

    LoginResponse exchangeOAuth2(String code);

    String getOAuth2RedisKey(String code);

    LoginResponse verifyMfa(MfaRequest.VerificationMfaRequest request);

    Map<String, Boolean> checkEmailsExist(List<String> emails);
}

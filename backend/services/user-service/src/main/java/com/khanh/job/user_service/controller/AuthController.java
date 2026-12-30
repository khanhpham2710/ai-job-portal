package com.khanh.job.user_service.controller;

import com.khanh.job.common.BaseController;
import com.khanh.job.dto.response.ApiResponse;
import com.khanh.job.user_service.dto.request.AuthRequests.*;
import com.khanh.job.user_service.dto.request.MfaRequest;
import com.khanh.job.user_service.dto.response.AuthResponse;
import com.khanh.job.user_service.dto.response.LoginResponse;
import com.khanh.job.user_service.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController extends BaseController {
    private final AuthService authService;

    @PostMapping("/signup")
    public ApiResponse<AuthResponse> signup(@RequestBody @Valid SignupRequest req) {
        return createSuccessResponse(authService.signup(req), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody @Valid LoginRequest req) {
        return createSuccessResponse(authService.login(req));
    }

    @PostMapping("/refresh")
    public LoginResponse refresh(@Valid @RequestBody RefreshTokenRequest req) {
        return authService.refresh(req.getRefreshToken());
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@Valid @RequestBody RefreshTokenRequest req) {
        authService.logout(req.getRefreshToken());
        return createSuccessResponse(null);
    }

    @PostMapping("/logout-all")
    public ApiResponse<Void> logoutAll() {
        authService.logoutAll();
        return createSuccessResponse(null);
    }

    @PostMapping("/verify-email")
    public ApiResponse<String> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        return createSuccessResponse(authService.verifyEmail(request));
    }

    @PostMapping("/resend-otp")
    public ApiResponse<String> resendOtp(@Valid @RequestBody ResendOtpRequest request) {
        return createSuccessResponse(authService.resendOtp(request));
    }

    @PostMapping("/forgot-password")
    public ApiResponse<String> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return createSuccessResponse(authService.forgotPassword(request));
    }

    @PostMapping("/reset-password")
    public ApiResponse<String> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return createSuccessResponse(authService.resetPassword(request));
    }

    @PostMapping("/verify/mfa")
    public ApiResponse<LoginResponse> verifyMfa(
            @Valid @RequestBody MfaRequest.VerificationMfaRequest verificationRequest) {
        LoginResponse response = authService.verifyMfa(verificationRequest);
        return createSuccessResponse(response);
    }

    @GetMapping("/check-emails-exist")
    public ApiResponse<Map<String, Boolean>> checkEmailsExist(
            @RequestParam @NotEmpty @Size(max = 5) List<@NotBlank @Email String> emails) {
        return createSuccessResponse(authService.checkEmailsExist(emails));
    }
}

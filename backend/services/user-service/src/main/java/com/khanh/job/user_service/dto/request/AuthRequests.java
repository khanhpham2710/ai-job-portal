package com.khanh.job.user_service.dto.request;

import com.khanh.job.domain.enums.user.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Data;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

@SuppressWarnings("NullAway.Init")
public class AuthRequests {
    @Data
    public static class SignupRequest {

        @NotBlank private String fullName;

        @Email @NotBlank private String email;

        @NotBlank @Size(min = 8) private String password;

        private @Nullable String phone;

        @NotEmpty private List<UserRole> roles = List.of();
    }

    @Data
    public static class LoginRequest {

        @Email @NotBlank private String email;

        @NotBlank private String password;
    }

    @Data
    public static class RefreshTokenRequest {
        @NotBlank String refreshToken;
    }

    @Data
    public static class VerifyEmailRequest {

        @NotBlank @Email @NonNull private String email;

        @NotBlank @Size(min = 6, max = 6) private String otp;
    }

    @Data
    public static class ResendOtpRequest {

        @NotBlank @Email private String email;
    }

    @Data
    public static class ForgotPasswordRequest {

        @NotBlank() @Email() private String email;
    }

    @Data
    public static class ResetPasswordRequest {

        @NotBlank() @Email() private String email;

        @NotBlank() @Size(min = 6, max = 6) private String otp;

        @NotBlank() @Size(min = 8) private @NonNull String newPassword;
    }
}

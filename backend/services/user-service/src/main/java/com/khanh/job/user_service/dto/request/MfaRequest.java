package com.khanh.job.user_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@SuppressWarnings("NullAway.Init")
public class MfaRequest {

    @Data
    public static class MfaConfirmRequest {
        @NotBlank @Pattern(regexp = "\\d{6}", message = "MFA code must be a valid 6-digit code") private String mfaCode;
    }

    @Data
    public static class VerificationMfaRequest {

        @NotBlank(message = "MFA token cannot be blank") private String mfaToken;

        @NotBlank(message = "Verification code cannot be blank") @Pattern(regexp = "\\d{6}", message = "Verification code must be a 6-digit number") private String code;
    }
}

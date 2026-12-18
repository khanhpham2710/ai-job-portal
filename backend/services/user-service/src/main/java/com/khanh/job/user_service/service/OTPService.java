package com.khanh.job.user_service.service;

public interface OTPService {
    String generateAndStoreOtp(String email, OtpType type);

    boolean validateOtp(String email, String otp, OtpType type);

    enum OtpType {
        EMAIL_VERIFICATION,
        PASSWORD_RESET
    }
}

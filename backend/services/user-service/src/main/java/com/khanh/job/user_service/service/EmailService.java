package com.khanh.job.user_service.service;

import org.jspecify.annotations.Nullable;
import org.springframework.scheduling.annotation.Async;

public interface EmailService {
    @Async
    void sendOtpEmail(String toEmail, @Nullable String username, String otp, String purpose);

    @Async
    void sendWelcomeEmail(String toEmail, @Nullable String username);
}

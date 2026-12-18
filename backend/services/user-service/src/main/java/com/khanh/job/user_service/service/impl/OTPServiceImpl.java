package com.khanh.job.user_service.service.impl;

import com.khanh.job.user_service.service.OTPService;
import com.khanh.job.utils.service.RedisService;
import java.security.SecureRandom;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OTPServiceImpl implements OTPService {
    private final StringRedisTemplate stringRedisTemplate;

    private final RedisService redisService;

    @Value("${application.security.jwt.public-paths[0].otp.expiry-minutes:10}")
    private int otpExpiryMinutes;

    @Value("${app.otp.length:6}")
    private int otpLength;

    private static final String OTP_PREFIX = "otp:";

    private static final String OTP_ATTEMPTS_PREFIX = "otp:attempts:";

    private static final int MAX_OTP_ATTEMPTS = 5;

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String generateAndStoreOtp(String email, OtpType type) {
        String otp = generateOtp();
        String key = buildKey(email, type);

        Duration duration = Duration.ofMinutes(otpExpiryMinutes);

        redisService.setStringWithTTL(key, otp, duration);

        return otp;
    }

    @Override
    public boolean validateOtp(String email, String otp, OtpType type) {
        String attemptsKey = OTP_ATTEMPTS_PREFIX + email + ":" + type;
        String currentAttempts = redisService.getString(attemptsKey);

        int attempts = currentAttempts == null ? 1 : Integer.parseInt(currentAttempts) + 1;

        if (attempts > MAX_OTP_ATTEMPTS) {
            throw new RuntimeException("Too many OTP attempts. Please request a new OTP.");
        }

        String key = buildKey(email, type);
        String storedOtp = redisService.getString(key);

        if (storedOtp == null) {
            return false;
        }

        if (!storedOtp.equals(otp)) {
            Duration remaining = redisService.getRemainingTTL(key);

            if (!remaining.isNegative() && !remaining.isZero()) {
                redisService.incrementWithTTL(attemptsKey, remaining);
            }

            return false;
        }

        redisService.delete(key);
        redisService.delete(attemptsKey);

        return true;
    }

    private String buildKey(String email, OtpType type) {
        return OTP_PREFIX + type.name().toLowerCase() + ":" + email;
    }

    private String generateOtp() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < otpLength; i++) {
            sb.append(secureRandom.nextInt(10));
        }

        return sb.toString();
    }
}

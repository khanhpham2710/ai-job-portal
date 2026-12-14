package com.khanh.job.user_service.service;

import java.time.Duration;
import java.util.UUID;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;

public interface JwtService {

    String generateAccessToken(UUID userId, UserDetails userDetails, UUID sessionId);

    String generateRefreshToken(UUID userId, UUID sessionId);

    Duration getRefreshTokenTls();

    Duration getAccessTokenTls();

    record ParseRefreshTokenResult(UUID userId, UUID sessionId) {}
    ;

    ParseRefreshTokenResult parseRefreshToken(String token) throws BadCredentialsException;

    String hashToken(String token);
}

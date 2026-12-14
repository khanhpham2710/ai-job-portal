package com.khanh.job.user_service.service.impl;

import com.khanh.job.common.CommonAppProperties;
import com.khanh.job.security.JwtClaims;
import com.khanh.job.user_service.config.UserAppProperties;
import com.khanh.job.user_service.service.JwtService;
import io.jsonwebtoken.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import javax.crypto.SecretKey;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class JwtServiceImpl implements JwtService {

    private final CommonAppProperties.Token access;
    private final CommonAppProperties.Token refresh;
    private final SecretKey accessKey;
    private final SecretKey refreshKey;

    public JwtServiceImpl(UserAppProperties props) {
        this.access = props.getSecurity().getJwt().getAccess();
        this.refresh = props.getRefresh().getToken();
        this.accessKey = access.getSecretKey();
        this.refreshKey = refresh.getSecretKey();
    }

    @Override
    public String generateAccessToken(UUID userId, UserDetails userDetails, UUID sessionId) {
        String email = userDetails.getUsername();

        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(Objects::nonNull)
                .toList();

        return base(userId, access, accessKey, sessionId)
                .claim(JwtClaims.EMAIL, email)
                .claim(JwtClaims.ROLES, roles)
                .compact();
    }

    @Override
    public String generateRefreshToken(UUID userId, UUID sessionid) {
        return base(userId, refresh, refreshKey, sessionid)
                .claim(JwtClaims.TYPE, JwtClaims.TYPE_REFRESH)
                .compact();
    }

    @Override
    public Duration getRefreshTokenTls() {
        return refresh.getExpiration();
    }

    @Override
    public Duration getAccessTokenTls() {
        return access.getExpiration();
    }

    @Override
    public ParseRefreshTokenResult parseRefreshToken(String token) throws BadCredentialsException {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(refreshKey)
                    .requireIssuer(refresh.getIssuer())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            if (!JwtClaims.TYPE_REFRESH.equals(claims.get(JwtClaims.TYPE, String.class))) {
                throw new BadCredentialsException("Not a refresh token");
            }
            String userId = claims.get(JwtClaims.USER_ID, String.class);
            String sessionId = claims.get(JwtClaims.SESSION_ID, String.class);
            if (userId == null || userId.isBlank() || sessionId == null || sessionId.isBlank()) {
                throw new BadCredentialsException("Token has no userId");
            }
            return new ParseRefreshTokenResult(UUID.fromString(userId), UUID.fromString(sessionId));
        } catch (JwtException | IllegalArgumentException ex) {
            throw new BadCredentialsException("Invalid or expired refresh token", ex);
        }
    }

    @Override
    public String hashToken(String token) {
        if (!StringUtils.hasText(token)) {
            throw new IllegalArgumentException("Refresh token cannot be null or empty");
        }

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashByBytes = digest.digest(token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hashByBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalArgumentException("SHA-256 algorithm is not avaiable", e);
        }
    }

    private JwtBuilder base(UUID userId, CommonAppProperties.Token cfg, SecretKey key, UUID sessionId) {
        Instant now = Instant.now();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .issuer(cfg.getIssuer())
                .subject(userId.toString())
                .claim(JwtClaims.USER_ID, userId.toString())
                .claim(JwtClaims.SESSION_ID, sessionId.toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(cfg.getExpiration())))
                .signWith(key);
    }
}

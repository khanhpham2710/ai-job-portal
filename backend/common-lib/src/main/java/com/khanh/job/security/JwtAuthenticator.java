package com.khanh.job.security;

import com.khanh.job.common.AppUserPrincipal;
import com.khanh.job.common.CommonAppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import javax.crypto.SecretKey;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public class JwtAuthenticator {

    private final SecretKey key;
    private final String issuer;

    public JwtAuthenticator(CommonAppProperties.Jwt jwt) {
        CommonAppProperties.Token accessTokenConfig = jwt.getAccess();

        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(accessTokenConfig.getSecret()));
        this.issuer = accessTokenConfig.getIssuer();
    }

    public Authentication authenticate(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .requireIssuer(issuer)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            if (JwtClaims.TYPE_REFRESH.equals(claims.get(JwtClaims.TYPE, String.class))) {
                throw new BadCredentialsException("Refresh token is not allowed here");
            }

            String userId = claims.get(JwtClaims.USER_ID, String.class);
            if (userId == null || userId.isBlank()) {
                throw new BadCredentialsException("Token has no userId");
            }

            UUID sessionId = UUID.fromString(claims.get(JwtClaims.SESSION_ID, String.class));

            List<?> userRoles = claims.get(JwtClaims.ROLES, List.class);
            List<?> userPermissions = claims.get(JwtClaims.PERMISSIONS, List.class);

            List<GrantedAuthority> authorities = Stream.concat(userRoles.stream(), userPermissions.stream())
                    .map(String.class::cast)
                    .map(SimpleGrantedAuthority::new)
                    .map(authority -> (GrantedAuthority) authority)
                    .toList();

            AppUserPrincipal principal =
                    new AppUserPrincipal(UUID.fromString(userId), claims.get(JwtClaims.EMAIL, String.class), sessionId);

            return UsernamePasswordAuthenticationToken.authenticated(principal, null, authorities);
        } catch (JwtException | IllegalArgumentException ex) {
            // IllegalArgumentException gồm cả UUID.fromString lỗi
            throw new BadCredentialsException("Invalid or expired token", ex);
        }
    }
}

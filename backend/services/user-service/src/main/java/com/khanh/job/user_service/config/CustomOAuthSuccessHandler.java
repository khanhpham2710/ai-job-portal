package com.khanh.job.user_service.config;

import com.khanh.job.domain.OAuthCallback;
import com.khanh.job.dto.response.BaseResponse;
import com.khanh.job.user_service.dto.response.LoginResponse;
import com.khanh.job.user_service.service.AuthService;
import com.khanh.job.utils.service.RedisService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.ObjectMapper;

@Component
@Slf4j
@RequiredArgsConstructor
public class CustomOAuthSuccessHandler implements AuthenticationSuccessHandler {
    private final AuthService authService;
    private final ObjectMapper objectMapper;
    private final RedisService redisService;
    private static final Duration CODE_TTL = Duration.ofSeconds(60);

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException, ServletException {
        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;

        log.info("================================");
        log.info("OAUTH2 LOGIN SUCCESSFUL");
        log.info("Authenticated user: {}", authentication.getName());

        OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
        OAuth2User principal = Objects.requireNonNull(oauth2User, "OAuth2 principal must not be null");

        String deviceInfo = request.getHeader("User-Agent");
        String ipAddress = request.getRemoteAddr();

        String provider = oauthToken.getAuthorizedClientRegistrationId();

        LoginResponse loginResponse = authService.loginOAuth2(provider, principal, deviceInfo, ipAddress);

        String callbackUrl = (String) request.getSession().getAttribute(OAuthCallback.CALLBACK_ATTRIBUTE);

        request.getSession().removeAttribute(OAuthCallback.CALLBACK_ATTRIBUTE);

        if (StringUtils.hasLength(callbackUrl)) {
            // Generate a cryptographically secure one-time code.
            byte[] randomBytes = new byte[32];
            secureRandom.nextBytes(randomBytes);

            String code = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);

            String redisKey = authService.getOAuth2RedisKey(code);

            redisService.setWithTTL(redisKey, loginResponse, CODE_TTL);

            String redirectUrl = UriComponentsBuilder.fromUriString(callbackUrl)
                    .queryParam("code", code)
                    .build()
                    .encode()
                    .toUriString();

            response.sendRedirect(redirectUrl);

            log.info("OAuth2 authentication successful. Redirecting to frontend.");
        } else {
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());

            objectMapper.writeValue(response.getWriter(), BaseResponse.success(loginResponse));
        }
    }
}

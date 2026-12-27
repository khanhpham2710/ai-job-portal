package com.khanh.job.user_service.config;

import com.khanh.job.dto.response.BaseResponse;
import com.khanh.job.user_service.dto.response.LoginResponse;
import com.khanh.job.user_service.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@Slf4j
@RequiredArgsConstructor
public class CustomOAuthSuccessHandler implements AuthenticationSuccessHandler {
    private final AuthService authService;
    private final ObjectMapper objectMapper;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException, ServletException {
        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;

        log.info("================================");
        log.info("GOOGLE LOGIN SUCCESSFUL");
        log.info("Authenticated user: {}", authentication.getName());

        OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
        OAuth2User principal = Objects.requireNonNull(oauth2User, "OAuth2 principal must not be null");

        String deviceInfo = request.getHeader("User-Agent");
        String ipAddress = request.getRemoteAddr();

        String provider = oauthToken.getAuthorizedClientRegistrationId();

        LoginResponse loginResponse = authService.loginOAuth2(provider, principal, deviceInfo, ipAddress);

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        objectMapper.writeValue(response.getWriter(), BaseResponse.success(loginResponse));
    }
}

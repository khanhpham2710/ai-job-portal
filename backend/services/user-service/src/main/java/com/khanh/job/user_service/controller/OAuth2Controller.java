package com.khanh.job.user_service.controller;

import com.khanh.job.common.BaseController;
import com.khanh.job.domain.OAuthCallback;
import com.khanh.job.dto.response.ApiResponse;
import com.khanh.job.user_service.dto.request.OAuth2ExchangeRequest;
import com.khanh.job.user_service.dto.response.LoginResponse;
import com.khanh.job.user_service.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/oauth2")
public class OAuth2Controller extends BaseController {
    private final AuthService authService;

    @GetMapping("/oauthlogin")
    public String home() {
        return """
                <a href="/oauth2/authorization/google">
                    Login with Google
                </a>
                """;
    }

    @GetMapping("/login")
    public void oauth2Login(@RequestParam String callbackUrl, HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        request.getSession().setAttribute(OAuthCallback.CALLBACK_ATTRIBUTE, callbackUrl);

        response.sendRedirect("/oauth2/authorization/google");
    }

    @PostMapping("/exchange")
    public ApiResponse<LoginResponse> exchange(@Valid @RequestBody OAuth2ExchangeRequest request) {

        LoginResponse loginResponse = authService.exchangeOAuth2(request.getCode());

        return createSuccessResponse(loginResponse);
    }

    @GetMapping("/me")
    public Map<String, Object> user(@AuthenticationPrincipal OAuth2User principal) {
        return principal.getAttributes();
    }
}

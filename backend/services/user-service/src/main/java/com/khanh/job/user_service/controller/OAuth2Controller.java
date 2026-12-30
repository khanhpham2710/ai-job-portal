package com.khanh.job.user_service.controller;

import com.khanh.job.common.BaseController;
import com.khanh.job.domain.OAuthCallback;
import com.khanh.job.domain.enums.user.OAuthProvider;
import com.khanh.job.dto.response.ApiResponse;
import com.khanh.job.user_service.dto.request.OAuth2ExchangeRequest;
import com.khanh.job.user_service.dto.response.LoginResponse;
import com.khanh.job.user_service.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.Locale;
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
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 8px;">
                        <a href="/oauth2/authorization/google"
                           style="display:block; padding:10px; text-align:center; text-decoration:none; color:white; background:#4285F4; border-radius:5px;">
                            Login with Google
                        </a>

                        <a href="/oauth2/authorization/github"
                           style="display:block; padding:10px; text-align:center; text-decoration:none; color:white; background:#333; border-radius:5px;">
                            Login with GitHub
                        </a>
                    </div>
                """;
    }

    @GetMapping("/login/{provider}")
    public void oauth2Login(
            @RequestParam String callbackUrl,
            @PathVariable OAuthProvider provider,
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {
        request.getSession().setAttribute(OAuthCallback.CALLBACK_ATTRIBUTE, callbackUrl);

        response.sendRedirect("/oauth2/authorization/" + provider.toString().toLowerCase(Locale.ROOT));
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

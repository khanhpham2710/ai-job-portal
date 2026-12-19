package com.khanh.job.job_portal_api_gateway.filter;

import com.khanh.job.exception.ErrorResponse;
import com.khanh.job.job_portal_api_gateway.dto.RateLimitResult;
import com.khanh.job.job_portal_api_gateway.service.RateLimiterService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class RateLimiterGlobalFilter extends OncePerRequestFilter implements Ordered {
    private static final AntPathMatcher MATCHER = new AntPathMatcher();
    private static final List<String> EXCLUDED_PATHS = List.of(
            "/health",
            "/actuator/**",
            //            "/fallback/**",
            "/api-docs/**",
            "/v3/api-docs/**",
            "/swagger-ui.html",
            "/swagger-ui/**",
            "/webjars/**",
            "/api/*/api-docs/**",
            "/api/*/v3/api-docs/**");

    private final RateLimiterService rateLimiterService;
    private final ObjectMapper objectMapper;

    @Override
    public int getOrder() {
        return -100;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        String path = request.getRequestURI();
        return EXCLUDED_PATHS.stream().anyMatch(p -> MATCHER.match(p, path));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String clientId = request.getRemoteAddr();

        RateLimitResult result = rateLimiterService.check(clientId);

        response.setHeader("X-RateLimit-Limit", String.valueOf(rateLimiterService.getCapacity(clientId)));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(Math.max(result.remaining(), 0)));

        if (!result.allowed()) {
            response.setHeader("Retry-After", String.valueOf(result.retryAfterSeconds()));
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());

            objectMapper.writeValue(response.getOutputStream(), ErrorResponse.error("Too many request"));
            return;
        }

        filterChain.doFilter(request, response);
    }
}

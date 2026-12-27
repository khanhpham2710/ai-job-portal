package com.khanh.job.user_service.config;

import com.khanh.job.common.CommonAppProperties;
import com.khanh.job.security.JwtAuthEntryPoint;
import com.khanh.job.security.JwtAuthenticationFilter;
import com.khanh.job.security.JwtAuthenticator;
import com.khanh.job.utils.service.SessionService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class SecurityConfig {
    private final JwtAuthEntryPoint jwtAuthEntryPoint;

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticator jwtAuthenticator,
            SessionService sessionService,
            CommonAppProperties props,
            OAuth2AuthorizationRequestResolver authorizationRequestResolver)
            throws Exception {
        String[] publicPaths = props.getSecurity().getJwt().getPublicPaths().toArray(String[]::new);

        http.cors(c -> {})
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                // Required for OAuth2 authorization request and callback.
                // JWT authentication remains available through the JWT filter.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(auth -> auth.requestMatchers(publicPaths)
                        .permitAll()
                        // OAuth2 login endpoints
                        .requestMatchers("/me", "/calendar.html", "/favicon.ico", "/css/**", "/js/**", "/images/**")
                        .permitAll()
                        .requestMatchers("/oauthlogin", "/oauth2/**")
                        .permitAll()
                        .anyRequest()
                        .authenticated())
                .oauth2Login(oauth2 -> oauth2.authorizationEndpoint(
                                endpoint -> endpoint.authorizationRequestResolver(authorizationRequestResolver))
                        .successHandler((request, response, authentication) -> {
                            log.info("================================");
                            log.info("GOOGLE LOGIN SUCCESSFUL");
                            log.info("Authenticated user: {}", authentication.getName());
                            log.info("Redirecting to calendar.html");
                            log.info("================================");

                            response.sendRedirect("/me");
                        }))
                .exceptionHandling(e -> e.authenticationEntryPoint(jwtAuthEntryPoint))
                .addFilterBefore(
                        new JwtAuthenticationFilter(jwtAuthenticator, sessionService),
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(List.of("*"));

        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}

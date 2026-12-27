package com.khanh.job.domain.enums.user;

import com.khanh.job.exception.ValidationException;
import java.util.Locale;
import org.jspecify.annotations.Nullable;
import org.springframework.security.oauth2.core.user.OAuth2User;

public enum OAuthProvider {
    GOOGLE,
    GITHUB,
    FACEBOOK;

    public static OAuthProvider getProvider(String provider) {
        if (provider.isBlank()) {
            throw new ValidationException("Invalid OAuth provider");
        }

        return switch (provider.toLowerCase(Locale.ROOT)) {
            case "google" -> GOOGLE;
            case "github" -> GITHUB;
            case "facebook" -> FACEBOOK;
            default -> throw new ValidationException("Unsupported OAuth provider");
        };
    }

    public static @Nullable String getProviderUserId(OAuthProvider provider, OAuth2User principal) {

        return switch (provider) {
            case GOOGLE -> principal.getAttribute("sub");

            case FACEBOOK -> principal.getAttribute("id");

            default -> null;
        };
    }

    public static boolean isEmailVerified(OAuthProvider provider, OAuth2User principal) {

        Boolean verified =
                switch (provider) {
                    case GOOGLE, GITHUB, FACEBOOK -> principal.getAttribute("email_verified");
                };

        return Boolean.TRUE.equals(verified);
    }
}

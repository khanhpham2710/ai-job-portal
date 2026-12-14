package com.khanh.job.security;

import com.khanh.job.common.MessageConstant;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Aspect
public class SecurityAspect {

    @Before("@annotation(requireRole)")
    public void checkRoles(JoinPoint joinPoint, RequireRole requireRole) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new SecurityException(MessageConstant.ERROR_UNAUTHENTICATED);
        }

        if (requireRole.value().length == 0) {
            return;
        }

        boolean hasRequiredRole = authentication.getAuthorities().stream()
                .anyMatch(authority -> java.util.Arrays.stream(requireRole.value())
                        .anyMatch(role -> role.authority().equals(authority.getAuthority())));

        if (!hasRequiredRole) {
            throw new SecurityException("Access Denied: You do not have the required role.");
        }
    }
}

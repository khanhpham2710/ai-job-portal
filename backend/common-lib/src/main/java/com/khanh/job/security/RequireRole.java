package com.khanh.job.security;

import com.khanh.job.domain.enums.user.UserRole;
import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {
    UserRole[] value() default {};
}

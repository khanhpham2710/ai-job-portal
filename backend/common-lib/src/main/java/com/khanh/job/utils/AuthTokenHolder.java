package com.khanh.job.utils;

import org.jspecify.annotations.Nullable;
import org.springframework.core.task.TaskDecorator;
import org.springframework.http.HttpHeaders;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public final class AuthTokenHolder {
    private static final ThreadLocal<@Nullable String> TOKEN = new ThreadLocal<>();

    public static @Nullable String current() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            return attrs.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
        }
        return TOKEN.get();
    }

    public static TaskDecorator decorator() {
        return task -> {
            String token = current(); // chạy trên thread gửi task
            return () -> {
                String previous = TOKEN.get();
                TOKEN.set(token);
                try {
                    task.run();
                } finally {
                    if (previous == null) TOKEN.remove();
                    else TOKEN.set(previous); // cần khi dùng CallerRunsPolicy
                }
            };
        };
    }
}

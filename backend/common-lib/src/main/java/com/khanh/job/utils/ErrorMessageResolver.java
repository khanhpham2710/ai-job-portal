package com.khanh.job.utils;

import com.khanh.job.common.MessageConstant;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ErrorMessageResolver {

    private final MessageSource messageSource;

    public String msg(String key, Object @Nullable ... args) {
        String message = messageSource.getMessage(stripBraces(key), args, key, LocaleContextHolder.getLocale());

        return message != null ? message : msg(MessageConstant.ERROR_INVALID_VALUE);
    }

    private static String stripBraces(String key) {
        return key.startsWith("{") && key.endsWith("}") ? key.substring(1, key.length() - 1) : key;
    }
}

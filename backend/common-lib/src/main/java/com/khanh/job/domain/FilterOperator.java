package com.khanh.job.domain;

import lombok.Getter;
import org.jspecify.annotations.NonNull;

import java.util.Arrays;

@Getter
public enum FilterOperator {
    EQUAL("="),
    NOT_EQUAL("!="),
    MORE(">"),
    LESS("<"),
    MORE_OR_EQUAL(">="),
    LESS_OR_EQUAL("<="),
    LIKE("~"),
    IN("@"),
    ;

    @NonNull
    private final String code;

    FilterOperator(@NonNull String code) {
        this.code = code;
    }

    public static FilterOperator fromCode(String code) {
        return Arrays.stream(values())
                .filter(operator -> operator.getCode().equals(code))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Unsupported operator: " + code));
    }
}

package com.khanh.job.common;

import com.khanh.job.domain.FilterOperator;
import lombok.*;
import org.jspecify.annotations.NonNull;

@Data
@AllArgsConstructor
public class FilterDescription {
    @NonNull private String field;

    @NonNull private String value;

    @NonNull private FilterOperator operator;

    public static final String SEARCH_ALL_FIELD = "searchAll";
}

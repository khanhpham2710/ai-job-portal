package com.khanh.job.common;

import com.khanh.job.domain.FilterOperator;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.NonNull;

@Data
@NoArgsConstructor
public class FilterDescription {
    @NonNull private String field;
    @NonNull private String value;
    @NonNull private FilterOperator operator;
}

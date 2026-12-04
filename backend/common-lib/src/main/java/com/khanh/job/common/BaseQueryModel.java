package com.khanh.job.common;

import com.khanh.job.domain.FilterOperator;
import com.khanh.job.domain.SortOrder;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

@Setter
@Getter
public class BaseQueryModel {

    private Integer page = 1;

    private Integer pageSize = 10;

    private String sort = "";

    private @Nullable SortOrder orderBy;

    private @Nullable String filters;

    public BaseQueryModel() {
        convertFilterDescription();
    }

    public void setFilters(@Nullable String filters) {
        this.filters = filters;
        convertFilterDescription();
    }

    public long getOffset() {
        return (long) (this.page - 1) * this.pageSize;
    }

    private List<FilterDescription> filtersDescriptions = new ArrayList<>();

    private void convertFilterDescription() {
        this.filtersDescriptions = new ArrayList<>();

        if (this.filters == null || this.filters.isBlank()) {
            return;
        }

        String[] filters = this.filters.trim().split("\\s+AND\\s+");

        Set<String> allCodes = Arrays.stream(FilterOperator.values())
                .map(FilterOperator::getCode)
                .collect(Collectors.toSet());

        String operators = allCodes.stream().map(Pattern::quote).collect(Collectors.joining("|"));

        Pattern pattern = Pattern.compile("^(\\w+)\\s*(" + operators + ")\\s*'([^']*)'$");

        List<FilterDescription> newFilterDescriptions = new ArrayList<>();

        for (String filter : filters) {
            Matcher matcher = pattern.matcher(filter.trim());

            if (matcher.matches() && matcher.group(2) != null && allCodes.contains(matcher.group(2))) {
                FilterDescription description = new FilterDescription(
                        matcher.group(1), matcher.group(3), FilterOperator.fromCode(matcher.group(2)));

                newFilterDescriptions.add(description);
            }
        }

        this.filtersDescriptions = newFilterDescriptions;
    }

    public Optional<FilterDescription> getFilterValueByField(@NonNull String field) {
        return this.filtersDescriptions.stream()
                .filter(f -> f.getField().equals(field))
                .findFirst();
    }
}

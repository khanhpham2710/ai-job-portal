package com.khanh.job.mapper;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.jspecify.annotations.Nullable;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface GlobalDateTimeMapper {

    default @Nullable LocalDateTime mapInstantToLocalDateTime(Instant value) {
        return value == null ? null : LocalDateTime.ofInstant(value, ZoneOffset.UTC);
    }

    default @Nullable Instant mapLocalDateTimeToInstant(LocalDateTime value) {
        return value == null ? null : value.toInstant(ZoneOffset.UTC);
    }

    default @Nullable LocalDate mapToLocalDateTimeToLocalDate(LocalDateTime value) {
        return value == null ? null : value.toLocalDate();
    }

    default @Nullable LocalDateTime mapLocalDateToLocalDateTime(LocalDate value) {
        return value == null ? null : value.atStartOfDay();
    }
}

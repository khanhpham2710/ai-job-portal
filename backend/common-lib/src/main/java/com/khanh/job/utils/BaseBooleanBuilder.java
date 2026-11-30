package com.khanh.job.utils;

import com.khanh.job.domain.BaseEntity;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.DateTimePath;
import com.querydsl.core.types.dsl.EntityPathBase;
import com.querydsl.core.types.dsl.PathBuilder;

import java.time.Instant;

public final class BaseBooleanBuilder {

    private BaseBooleanBuilder() {}

    private static <T extends BaseEntity> DateTimePath<Instant> getDeletedAt(
            EntityPathBase<T> entity) {
        return new PathBuilder<>(entity.getType(), entity.getMetadata())
                .getDateTime("deletedAt", Instant.class);
    }

    public static BooleanExpression active(DateTimePath<Instant> deletedAt) {
        Instant now = Instant.now();
        return deletedAt.isNull().or(deletedAt.gt(now));
    }

    public static <T extends BaseEntity> BooleanExpression active(EntityPathBase<T> entity) {
        return active(getDeletedAt(entity));
    }

    public static BooleanExpression deleted(DateTimePath<Instant> deletedAt) {
        Instant now = Instant.now();
        return deletedAt.isNotNull().and(deletedAt.loe(now));
    }

    public static <T extends BaseEntity> BooleanExpression deleted(EntityPathBase<T> entity) {
        return deleted(getDeletedAt(entity));
    }
}
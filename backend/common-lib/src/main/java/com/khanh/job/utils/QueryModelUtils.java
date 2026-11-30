package com.khanh.job.utils;

import com.khanh.job.common.BaseQueryModel;
import com.khanh.job.domain.SortOrder;
import com.khanh.job.dto.response.PaginationResponse;
import com.querydsl.core.types.*;
import com.querydsl.core.types.dsl.ComparableExpressionBase;
import com.querydsl.core.types.dsl.EntityPathBase;
import com.querydsl.core.types.dsl.PathBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

public final class QueryModelUtils {

    private QueryModelUtils() {}

    /**
     * @param countExpr ví dụ: company.id.countDistinct() khi có join collection / distinct
     */
    public static <T> PaginationResponse<T> paginateEntity(
            @NonNull JPAQuery<?> baseQuery,
            @NonNull BaseQueryModel queryModel,
            @NonNull EntityPathBase<T> entityPath,
            @NonNull Expression<Long> countExpr
    ) {
        Long total = count(baseQuery, countExpr);
        JPAQuery<T> dataQuery = baseQuery.clone().select(entityPath);

        applySorting(dataQuery, queryModel, entityPath);

        return fetchPage(dataQuery, queryModel, total);
    }

    // ---------- Projection ----------

    /**
     * @param countExpr ví dụ: company.id.countDistinct() khi có join collection / distinct
     */
    public static <T> PaginationResponse<T> paginateProjection(
            @NonNull JPAQuery<?> baseQuery,
            @NonNull BaseQueryModel queryModel,
            @NonNull FactoryExpression<T> projection,
            @NonNull Expression<Long> countExpr
    ) {
        Long total = count(baseQuery, countExpr);
        JPAQuery<T> dataQuery = baseQuery.clone().select(projection);

        applySorting(dataQuery, queryModel, projection);

        return fetchPage(dataQuery, queryModel, total);
    }

    // =====================================================================
    // PRIVATE helpers
    // =====================================================================

    private static Long count(JPAQuery<?> baseQuery, Expression<Long> countExpr) {
        // clone() để không làm bẩn baseQuery (còn dùng lại cho data query)
        return baseQuery.clone().select(countExpr).fetchOne();
    }

    private static <T> PaginationResponse<T> fetchPage(
            JPAQuery<T> query,
            BaseQueryModel queryModel,
            @Nullable Long total
    ) {
        List<T> data = query
                .offset(queryModel.getOffset())
                .limit(queryModel.getPageSize())
                .fetch();

        return PaginationResponse.pagination(
                data,
                queryModel.getPage(),
                queryModel.getPageSize(),
                total != null ? total : 0L
        );
    }

    // Sort Entity
    private static void applySorting(
            JPAQuery<?> query,
            BaseQueryModel queryModel,
            EntityPathBase<?> entityPath
    ) {
        if (queryModel.getSort() == null
                || queryModel.getSort().isBlank()) {
            return;
        }

        PathBuilder<?> path = new PathBuilder<>(
                entityPath.getType(),
                entityPath.getMetadata()
        );

        Order order = queryModel.getOrderBy() == SortOrder.DESC
                ? Order.DESC
                : Order.ASC;

        query.orderBy(new OrderSpecifier<>(
                order,
                path.getComparable(
                        queryModel.getSort(),
                        Comparable.class
                )
        ));
    }

    // Sort Projection
    private static void applySorting(
            JPAQuery<?> query,
            BaseQueryModel queryModel,
            FactoryExpression<?> projection
    ) {
        if (queryModel.getSort() == null
                || queryModel.getSort().isBlank()) {
            return;
        }

        Expression<?> expression = projection.getArgs()
                .stream()
                .filter(arg -> getAlias(arg)
                        .equals(queryModel.getSort()))
                .map(QueryModelUtils::getSourceExpression)
                .findFirst()
                .orElse(null);

        if (!(expression instanceof ComparableExpressionBase<?> comparable)) {
            return;
        }

        Order order = queryModel.getOrderBy() == SortOrder.DESC
                ? Order.DESC
                : Order.ASC;

        query.orderBy(createOrderSpecifier(order, comparable));
    }

    private static String getAlias(Expression<?> expression) {
        if (expression instanceof Operation<?> operation
                && operation.getOperator() == Ops.ALIAS) {
            return operation.getArg(1).toString();
        }

        return "";
    }

    private static Expression<?> getSourceExpression(
            Expression<?> expression
    ) {
        if (expression instanceof Operation<?> operation
                && operation.getOperator() == Ops.ALIAS) {
            return operation.getArg(0);
        }

        return expression;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static OrderSpecifier<?> createOrderSpecifier(
            Order order,
            ComparableExpressionBase<?> expression
    ) {
        return new OrderSpecifier(order, expression);
    }
}
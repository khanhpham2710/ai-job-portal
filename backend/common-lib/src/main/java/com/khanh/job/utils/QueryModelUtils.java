package com.khanh.job.utils;

import com.khanh.job.common.BaseQueryModel;
import com.khanh.job.common.CommonProjection;
import com.khanh.job.common.FilterDescription;
import com.khanh.job.config.PostgresFtsFunctionContributor;
import com.khanh.job.domain.FilterOperator;
import com.khanh.job.domain.SortOrder;
import com.khanh.job.dto.response.PaginationResponse;
import com.querydsl.core.types.*;
import com.querydsl.core.types.dsl.EntityPathBase;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.PathBuilder;
import com.querydsl.core.types.dsl.StringExpression;
import com.querydsl.jpa.impl.JPAQuery;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.core.convert.ConversionException;
import org.springframework.util.ClassUtils;

/**
 * Các bước được tách riêng, caller tự ghép:
 *
 * <pre>
 * JPAQuery&lt;?&gt; query = jpaQueryFactory
 *         .from(company)
 *         .join(company.owner, owner)
 *         .where(BaseBooleanBuilder.active(company));
 *
 * // searchAll tìm trong các cột search_text truyền vào (OR giữa các bảng).
 * // Với projection, các cột tính toán (case when...) kiểu String/Number cũng được đưa vào.
 * List&lt;Predicate&gt; predicates = QueryModelUtils.applyFilters(
 *         queryModel, projection, company.searchText.value, owner.searchText.value);
 * query.where(predicates.toArray(new Predicate[0]));
 *
 * Long total = QueryModelUtils.count(query, company.id.countDistinct());
 *
 * JPAQuery&lt;Dto&gt; dataQuery = query.clone().select(projection);
 * QueryModelUtils.applySorting(dataQuery, queryModel, projection);
 * QueryModelUtils.applyPagination(dataQuery, queryModel);
 *
 * List&lt;Dto&gt; data = dataQuery.fetch();
 * return QueryModelUtils.toPaginationResponse(data, queryModel, total);
 * </pre>
 */
public final class QueryModelUtils {
    private QueryModelUtils() {}

    private static final Map<Class<?>, Map<String, Class<?>>> FIELD_TYPES =
            new ConcurrentHashMap<>();

    /** Escape char dùng cho LIKE. */
    private static final char LIKE_ESCAPE = '!';

    /**
     * Field của BaseEntity: bị loại khỏi search_text (xem hàm set_search_text), nên khi được chọn
     * trong projection thì searchAll tìm trực tiếp trên cột đó (ép về string).
     */
    private static final Set<String> BASE_ENTITY_FIELDS =
            Set.of("createdAt", "updatedAt", "createdBy", "updatedBy", "deletedAt");

    // =====================================================================
    // PUBLIC API
    // =====================================================================

    // ---------- Filter ----------

    /**
     * Entity: build danh sách predicate từ filter của queryModel. Caller tự gắn vào query: {@code
     * query.where(predicates.toArray(new Predicate[0]))}.
     *
     * @param searchColumns các cột search_text (đã lưu chữ thường) dùng cho filter {@code
     *     searchAll}. Truyền cột của mọi bảng đang join muốn tìm. Nếu không truyền mà client gửi
     *     searchAll thì ném IllegalArgumentException.
     */
    public static List<Predicate> applyFilters(
            @NonNull BaseQueryModel queryModel,
            @NonNull EntityPathBase<?> entityPath,
            StringExpression... searchColumns) {
        return buildPredicates(
                queryModel,
                field -> entityField(entityPath, field),
                Arrays.asList(searchColumns),
                List.of());
    }

    /**
     * Projection: tương tự bản entity, tìm field theo alias của projection. Ngoài search_text, các
     * cột tính toán (case when, hàm...) của projection có kiểu String/Number cũng được đưa vào
     * searchAll. Cột chứa aggregate hoặc subquery bị bỏ qua (không dùng được trong WHERE).
     */
    public static List<Predicate> applyFilters(
            @NonNull BaseQueryModel queryModel,
            @NonNull FactoryExpression<?> projection,
            StringExpression... searchColumns) {
        return buildPredicates(
                queryModel,
                field -> projectionField(projection, field),
                Arrays.asList(searchColumns),
                projectionComputedColumns(projection));
    }

    // ---------- Count ----------

    /**
     * Đếm tổng số bản ghi, không thay đổi baseQuery.
     *
     * @param countExpr ví dụ: company.id.countDistinct() khi có join collection / distinct
     */
    public static @Nullable Long count(
            @NonNull JPAQuery<?> baseQuery, @NonNull Expression<Long> countExpr) {
        return baseQuery.clone().select(countExpr).fetchOne();
    }

    // ---------- Sort ----------

    /** Sort Entity: thêm orderBy vào query (query bị thay đổi). */
    public static void applySorting(
            @NonNull JPAQuery<?> query,
            @NonNull BaseQueryModel queryModel,
            @NonNull EntityPathBase<?> entityPath) {
        String sortField = queryModel.getSort();
        if (sortField == null || sortField.isBlank()) {
            return;
        }

        if (!fieldTypes(entityPath.getType()).containsKey(sortField)) {
            throw new IllegalArgumentException("Field '%s' not found".formatted(sortField));
        }

        PathBuilder<?> path = new PathBuilder<>(entityPath.getType(), entityPath.getMetadata());

        query.orderBy(
                new OrderSpecifier<>(
                        toOrder(queryModel), path.getComparable(sortField, Comparable.class)));
    }

    /** Sort Projection: thêm orderBy vào query (query bị thay đổi). */
    public static void applySorting(
            @NonNull JPAQuery<?> query,
            @NonNull BaseQueryModel queryModel,
            @NonNull FactoryExpression<?> projection) {
        String sortField = queryModel.getSort();
        if (sortField == null || sortField.isBlank()) {
            return;
        }

        Expression<?> expression = projectionField(projection, sortField);

        if (!Comparable.class.isAssignableFrom(expression.getType())) {
            throw new IllegalArgumentException("Field '%s' is not sortable".formatted(sortField));
        }

        query.orderBy(createOrderSpecifier(toOrder(queryModel), expression));
    }

    // ---------- Pagination ----------

    /** Áp offset + pageSize vào query (query bị thay đổi). Gọi sau applySorting. */
    public static void applyPagination(
            @NonNull JPAQuery<?> query, @NonNull BaseQueryModel queryModel) {
        query.offset(queryModel.getOffset()).limit(queryModel.getPageSize());
    }

    /** Đóng gói dữ liệu đã fetch thành PaginationResponse; total lấy từ {@link #count}. */
    public static <T> PaginationResponse<T> toPaginationResponse(
            @NonNull List<T> data, @NonNull BaseQueryModel queryModel, @Nullable Long total) {
        return PaginationResponse.pagination(
                data, queryModel.getPage(), queryModel.getPageSize(), total != null ? total : 0L);
    }

    // =====================================================================
    // PRIVATE helpers
    // =====================================================================

    // ---------- Filter ----------

    private static List<Predicate> buildPredicates(
            BaseQueryModel queryModel,
            Function<String, Expression<?>> fieldResolver,
            List<StringExpression> searchColumns,
            List<Expression<String>> computedColumns) {
        List<FilterDescription> filters = queryModel.getFiltersDescriptions();
        if (filters == null || filters.isEmpty()) {
            return new ArrayList<>();
        }

        List<Predicate> predicates = new ArrayList<>();
        for (FilterDescription filter : filters) {
            if (FilterDescription.SEARCH_ALL_FIELD.equals(filter.getField())) {
                var predicate = toSearchAllPredicate(filter, searchColumns, computedColumns);
                if (predicate != null) predicates.add(toSearchAllPredicate(filter, searchColumns, computedColumns));
            } else {
                predicates.add(toPredicate(filter, fieldResolver.apply(filter.getField())));
            }
        }
        return predicates;
    }

    @SuppressWarnings("unchecked")
    private static Predicate toPredicate(FilterDescription filter, Expression<?> expression) {
        Class<?> type = ClassUtils.resolvePrimitiveIfNecessary(expression.getType());
        FilterOperator operator = filter.getOperator();

        return switch (operator) {
            case EQUAL -> Expressions.booleanOperation(
                    Ops.EQ, expression, constant(filter, filter.getValue(), type));
            case NOT_EQUAL -> Expressions.booleanOperation(
                    Ops.NE, expression, constant(filter, filter.getValue(), type));
            case MORE -> compare(Ops.GT, filter, expression, type);
            case MORE_OR_EQUAL -> compare(Ops.GOE, filter, expression, type);
            case LESS -> compare(Ops.LT, filter, expression, type);
            case LESS_OR_EQUAL -> compare(Ops.LOE, filter, expression, type);
            case LIKE -> {
                // LIKE chạy trên mọi kiểu cơ bản: kiểu không phải String được ép về string.
                // UUID, collection, quan hệ entity không được hỗ trợ.
                if (!isSearchableType(type)) {
                    throw new IllegalArgumentException(
                            "Operator '%s' is not supported for field '%s'"
                                    .formatted(operator.getCode(), filter.getField()));
                }
                yield Expressions.asString(asString(expression))
                        .likeIgnoreCase(
                                "%" + escapeLike(filter.getValue()) + "%", LIKE_ESCAPE);
            }
            case IN -> {
                List<Object> values =
                        Arrays.stream(filter.getValue().split(","))
                                .map(String::trim)
                                .filter(v -> !v.isEmpty())
                                .map(v -> convert(filter, v, type))
                                .toList();
                if (values.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Filter '%s' needs at least one value".formatted(filter.getField()));
                }
                yield ExpressionUtils.in((Expression<Object>) expression, values);
            }
        };
    }

    /**
     * searchAll = OR của ba nhánh, mỗi nhánh chạy trên mọi nguồn text (các cột search_text và các
     * cột tính toán của projection):
     *
     * <ol>
     *   <li>{@code to_tsvector('simple', src) @@ plainto_tsquery('simple', value)} — khớp từng
     *       từ nguyên vẹn, AND các từ.
     *   <li>{@code to_tsvector('simple', src) @@ websearch_to_tsquery('simple', value)} — cú pháp
     *       kiểu Google: "cụm từ", -loại trừ, or.
     *   <li>Chuỗi con: mỗi từ khoá phải xuất hiện (AND) trong ít nhất một nguồn: {@code src like
     *       '%anh%'}. Đây là nhánh giúp "anh" khớp "khanh".
     * </ol>
     *
     * <p>search_text đã lưu chữ thường nên dùng {@code like} thường để index pg_trgm được dùng.
     * Cột tính toán không có index nên dùng like không phân biệt hoa thường.
     */
    private static @Nullable Predicate toSearchAllPredicate(
            FilterDescription filter,
            List<StringExpression> searchColumns,
            List<Expression<String>> computedColumns) {
        if (searchColumns == null || searchColumns.isEmpty()) {
            throw new IllegalArgumentException("searchAll is not supported for this query");
        }

        String value = normalizeSearchValue(filter.getValue());

        List<Expression<String>> sources = new ArrayList<>(searchColumns);
        sources.addAll(computedColumns);

        // Nhánh 1 + 2: full-text trên từng nguồn
        List<Predicate> plain = new ArrayList<>();
        List<Predicate> web = new ArrayList<>();
        for (Expression<String> source : sources) {
            // Hibernate 7 không nhận function boolean đứng một mình làm predicate nên phải có "= true".
            // Postgres tự rút gọn "(a @@ b) = true" thành "a @@ b" khi plan nên index vẫn dùng được.
            plain.add(
                    Expressions.booleanTemplate(
                            "function('" + PostgresFtsFunctionContributor.FN_TS_PLAIN + "', {0}, {1}) = true", source, value));
            web.add(
                    Expressions.booleanTemplate(
                            "function('" + PostgresFtsFunctionContributor.FN_TS_WEB + "', {0}, {1}) = true", source, value));
        }

        // Nhánh 3: chuỗi con, AND giữa các từ khoá, OR giữa các nguồn
        List<Predicate> perKeyword = new ArrayList<>();
        for (String keyword : value.split("\\s+")) {
            String pattern = "%" + escapeLike(keyword) + "%";
            List<Predicate> anySource = new ArrayList<>();
            for (StringExpression column : searchColumns) {
                anySource.add(column.like(pattern, LIKE_ESCAPE));
            }
            for (Expression<String> computed : computedColumns) {
                anySource.add(Expressions.asString(computed).likeIgnoreCase(pattern, LIKE_ESCAPE));
            }
            perKeyword.add(ExpressionUtils.anyOf(anySource));
        }
        Predicate substring = ExpressionUtils.allOf(perKeyword);

        return ExpressionUtils.anyOf(
                ExpressionUtils.anyOf(plain), ExpressionUtils.anyOf(web), substring);
    }

    /** Trim + chữ thường; lỗi nếu rỗng. */
    private static String normalizeSearchValue(String raw) {
        String value = raw.trim().toLowerCase(Locale.ROOT);
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Search value must not be empty");
        }
        return value;
    }

    /** Escape ký tự đặc biệt của LIKE (escape char là '!'). */
    private static String escapeLike(String raw) {
        return raw.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }

    // ---------- Computed columns of a projection ----------

    /**
     * Cột tính toán của projection (không phải Path/Constant) có kiểu String hoặc Number, dùng
     * được trong WHERE. Ví dụ: case when ... then 'A' else 'B' end. Các cột boolean, aggregate,
     * subquery bị bỏ qua.
     */
    private static List<Expression<String>> projectionComputedColumns(
            FactoryExpression<?> projection) {
        return projection.getArgs().stream()
                .map(QueryModelUtils::getSourceExpression)
                .filter(e -> !(e instanceof Constant<?>))
                .filter(
                        e ->
                                isBaseEntityColumn(e)
                                        || (!(e instanceof Path<?>) && isTextOrNumber(e.getType())))
                .filter(QueryModelUtils::isUsableInWhere)
                .map(QueryModelUtils::asString)
                .toList();
    }

    /** Cột thật của BaseEntity (createdAt, updatedAt...), không phụ thuộc alias trong projection. */
    private static boolean isBaseEntityColumn(Expression<?> expression) {
        return expression instanceof Path<?> path
                && BASE_ENTITY_FIELDS.contains(path.getMetadata().getName());
    }

    private static boolean isTextOrNumber(Class<?> rawType) {
        Class<?> type = ClassUtils.resolvePrimitiveIfNecessary(rawType);
        return CharSequence.class.isAssignableFrom(type) || Number.class.isAssignableFrom(type);
    }

    /** false nếu biểu thức chứa aggregate hoặc subquery. */
    private static boolean isUsableInWhere(Expression<?> expression) {
        if (expression instanceof SubQueryExpression<?>) {
            return false;
        }
        if (expression instanceof Operation<?> operation) {
            if (operation.getOperator() instanceof Ops.AggOps) {
                return false;
            }
            for (Expression<?> arg : operation.getArgs()) {
                if (!isUsableInWhere(arg)) {
                    return false;
                }
            }
        } else if (expression instanceof TemplateExpression<?> template) {
            for (Object arg : template.getArgs()) {
                if (arg instanceof Expression<?> nested && !isUsableInWhere(nested)) {
                    return false;
                }
            }
        }
        return true;
    }

    // ---------- Field helpers ----------

    private static Predicate compare(
            Ops op, FilterDescription filter, Expression<?> expression, Class<?> type) {
        if (!Comparable.class.isAssignableFrom(type)) {
            throw new IllegalArgumentException(
                    "Operator '%s' is not supported for field '%s'"
                            .formatted(filter.getOperator().getCode(), filter.getField()));
        }
        return Expressions.booleanOperation(op, expression, constant(filter, filter.getValue(), type));
    }

    private static Expression<?> constant(FilterDescription filter, String raw, Class<?> type) {
        return ConstantImpl.create(convert(filter, raw, type));
    }

    private static Object convert(FilterDescription filter, String raw, Class<?> type) {
        Object value;
        try {
            value = CommonProjection.SERVICE.convert(raw, type);
        } catch (ConversionException e) {
            throw new IllegalArgumentException(
                    "Invalid value '%s' for field '%s'".formatted(raw, filter.getField()));
        }
        if (value == null) {
            throw new IllegalArgumentException(
                    "Invalid value '%s' for field '%s'".formatted(raw, filter.getField()));
        }
        return value;
    }

    private static Expression<?> entityField(EntityPathBase<?> entityPath, String field) {
        Class<?> fieldType = fieldTypes(entityPath.getType()).get(field);
        if (fieldType == null) {
            throw new IllegalArgumentException("Field '%s' not found".formatted(field));
        }
        if (!CommonProjection.SERVICE.canConvert(String.class, fieldType)) {
            throw new IllegalArgumentException("Field '%s' is not filterable".formatted(field));
        }

        PathBuilder<?> path = new PathBuilder<>(entityPath.getType(), entityPath.getMetadata());
        return path.get(field, fieldType);
    }

    // Projection: tìm cột theo alias, lấy biểu thức gốc (bỏ alias)
    private static Expression<?> projectionField(FactoryExpression<?> projection, String field) {
        return projection.getArgs().stream()
                .filter(arg -> getAlias(arg).equals(field))
                .map(QueryModelUtils::getSourceExpression)
                .findFirst()
                .orElseThrow(
                        () -> new IllegalArgumentException("Field '%s' not found".formatted(field)));
    }

    // ---------- Type helpers ----------

    /** Kiểu được phép dùng với LIKE: UUID và các kiểu phức tạp bị loại. */
    private static boolean isSearchableType(Class<?> rawType) {
        Class<?> type = ClassUtils.resolvePrimitiveIfNecessary(rawType);
        if (type == java.util.UUID.class) {
            return false;
        }
        return CharSequence.class.isAssignableFrom(type)
                || Number.class.isAssignableFrom(type)
                || type == Boolean.class
                || type == Character.class
                || type.isEnum()
                || java.time.temporal.Temporal.class.isAssignableFrom(type)
                || java.util.Date.class.isAssignableFrom(type);
    }

    /** String giữ nguyên, các kiểu khác: cast({0} as string). */
    @SuppressWarnings("unchecked")
    private static Expression<String> asString(Expression<?> expression) {
        if (expression.getType() == String.class) {
            return (Expression<String>) expression;
        }
        return Expressions.stringTemplate("cast({0} as string)", expression);
    }

    private static Map<String, Class<?>> fieldTypes(Class<?> type) {
        return FIELD_TYPES.computeIfAbsent(
                type,
                t -> {
                    Map<String, Class<?>> types = new HashMap<>();
                    for (Class<?> c = t; c != null && c != Object.class; c = c.getSuperclass()) {
                        for (Field field : c.getDeclaredFields()) {
                            if (!Modifier.isStatic(field.getModifiers()) && !field.isSynthetic()) {
                                types.putIfAbsent(field.getName(), field.getType());
                            }
                        }
                    }
                    return types;
                });
    }

    // ---------- Sort helpers ----------

    private static Order toOrder(BaseQueryModel queryModel) {
        return queryModel.getOrderBy() == SortOrder.DESC ? Order.DESC : Order.ASC;
    }

    private static String getAlias(Expression<?> expression) {
        if (expression instanceof Operation<?> operation && operation.getOperator() == Ops.ALIAS) {
            return operation.getArg(1).toString();
        }
        if (expression instanceof Path<?> path) {
            return path.getMetadata().getName();
        }
        return "";
    }

    private static Expression<?> getSourceExpression(Expression<?> expression) {
        if (expression instanceof Operation<?> operation && operation.getOperator() == Ops.ALIAS) {
            return operation.getArg(0);
        }
        return expression;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static OrderSpecifier<?> createOrderSpecifier(Order order, Expression<?> expression) {
        return new OrderSpecifier(order, expression);
    }
}
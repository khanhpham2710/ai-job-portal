package com.khanh.job.config;

import org.hibernate.boot.model.FunctionContributions;
import org.hibernate.boot.model.FunctionContributor;
import org.hibernate.type.StandardBasicTypes;

/**
 * Đăng ký toán tử @@ của Postgres thành function để dùng trong JPQL/Querydsl:
 *
 * <ul>
 *   <li>{@code function('ts_plain_match', text, query)} - plainto_tsquery
 *   <li>{@code function('ts_web_match', text, query)} - websearch_to_tsquery
 * </ul>
 *
 * Biểu thức to_tsvector('simple', col) phải khớp với index GIN đã tạo trong migration.
 */
public class PostgresFtsFunctionContributor implements FunctionContributor {
    public static final String FN_TS_PLAIN = "ts_plain_match";

    public static final String FN_TS_WEB = "ts_web_match";

    @Override
    public void contributeFunctions(FunctionContributions contributions) {
        var booleanType =
                contributions
                        .getTypeConfiguration()
                        .getBasicTypeRegistry()
                        .resolve(StandardBasicTypes.BOOLEAN);

        var registry = contributions.getFunctionRegistry();

        registry.registerPattern(
                FN_TS_PLAIN,
                "(to_tsvector('simple', ?1) @@ plainto_tsquery('simple', ?2))",
                booleanType);

        registry.registerPattern(
                FN_TS_WEB,
                "(to_tsvector('simple', ?1) @@ websearch_to_tsquery('simple', ?2))",
                booleanType);
    }
}
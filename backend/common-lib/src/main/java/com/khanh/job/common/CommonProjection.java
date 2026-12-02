package com.khanh.job.common;

import java.time.*;

import com.querydsl.core.Tuple;
import com.querydsl.core.types.Expression;
import com.querydsl.core.types.MappingProjection;
import com.querydsl.core.types.Operation;
import com.querydsl.core.types.Ops;
import com.querydsl.core.types.Path;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.PropertyAccessorFactory;
import org.springframework.core.convert.support.DefaultConversionService;

public final class CommonProjection<T> extends MappingProjection<T> {
    private final Class<T> type;
    private final Expression<?>[] columns;
    private final String[] properties;

    private CommonProjection(Class<T> type, Expression<?>[] columns) {
        super(type, columns);
        this.type = type;
        this.columns = columns;
        this.properties = new String[columns.length];
        for (int i = 0; i < columns.length; i++) {
            properties[i] = aliasOf(columns[i]);
        }
    }

    public static <T> CommonProjection<T> of(Class<T> type, Expression<?>... columns) {
        return new CommonProjection<>(type, columns);
    }

    @Override
    protected T map(Tuple row) {
        T bean = BeanUtils.instantiateClass(type);
        BeanWrapper wrapper = PropertyAccessorFactory.forBeanPropertyAccess(bean);
        wrapper.setConversionService(CommonProjection.SERVICE);

        for (int i = 0; i < columns.length; i++) {
            wrapper.setPropertyValue(properties[i], row.get(columns[i]));
        }
        return bean;
    }

    private static String aliasOf(Expression<?> expression) {
        if (expression instanceof Operation<?> op && op.getOperator() == Ops.ALIAS) {
            return op.getArg(1).toString();
        }
        if (expression instanceof Path<?> path) {
            return path.getMetadata().getName();
        }
        throw new IllegalArgumentException(
                "Unknown field, add .as(\"tên\"): " + expression);
    }

    public static final ZoneId ZONE = ZoneOffset.UTC;

    public static final DefaultConversionService SERVICE = new DefaultConversionService();

    static {
        SERVICE.addConverter(
                Instant.class, LocalDateTime.class, instant -> LocalDateTime.ofInstant(instant, ZONE));
        SERVICE.addConverter(
                LocalDateTime.class, Instant.class, local -> local.atZone(ZONE).toInstant());
        SERVICE.addConverter(String.class, Instant.class, Instant::parse);
        SERVICE.addConverter(String.class, LocalDateTime.class, LocalDateTime::parse);
        SERVICE.addConverter(String.class, LocalDate.class, LocalDate::parse);
        SERVICE.addConverter(String.class, Integer.class, Integer::parseInt);
        SERVICE.addConverter(String.class, Long.class, Long::parseLong);
    }
}

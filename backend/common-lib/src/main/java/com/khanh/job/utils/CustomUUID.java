package com.khanh.job.utils;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import org.hibernate.annotations.IdGeneratorType;

@IdGeneratorType(CustomUUIDGenerator.class)
@Retention(RUNTIME)
@Target({FIELD, METHOD})
public @interface CustomUUID {}

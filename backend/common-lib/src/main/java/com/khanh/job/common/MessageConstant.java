package com.khanh.job.common;

public final class MessageConstant {
    private MessageConstant() {}

    // ===== Error =====
    public static final String ERROR_USER_NOT_FOUND = "error.user.not_found";
    public static final String ERROR_COMPANY_NOT_FOUND = "error.company.not_found";
    public static final String ERROR_JOB_NOT_FOUND = "error.job.not_found";
    public static final String ERROR_JOB_CATEGORY_NOT_FOUND = "error.job_category.not_found";
    public static final String ERROR_RESUME_NOT_FOUND = "error.resume.not_found";
    public static final String ERROR_RESOURCE_NOT_FOUND = "error.resource.not_found";

    public static final String ERROR_AUTH_INVALID_CREDENTIALS = "error.auth.invalid_credentials";
    public static final String ERROR_UNAUTHENTICATED = "error.auth.unauthenticated";

    public static final String ERROR_REQUIRED_ROLE = "error.auth.required_role";
    public static final String ERROR_FORBIDDEN = "error.forbidden";
    public static final String ERROR_SERVICE_UNAVAILABLE = "error.service.unavailable";

    public static final String ERROR_RESUME_NOT_BELONG = "error.resume.not_belong";
    public static final String COMPANY_NOT_BELONG = "error.company.not_belong";
    public static final String NOT_COMPANY_ADMIN = "error.not_company_admin";

    public static final String EMAIL_EXISTS = "error.email.exists";
    public static final String COMPANY_NAME_EXISTS = "error.company_name.exists";
    public static final String COMPANY_NUMBER_EXISTS = "error.company_number.exists";
    public static final String CATEGORY_NAME_EXISTS = "error.category_name.exists";
    public static final String CAN_NOT_SELF_ASSIGN_ADMIN = "error.can_not_assign_admin";
    public static final String ERROR_CONFLICT = "error.conflict";

    public static final String ERROR_ENTITY_ALREADY_EXISTS = "error.entity.existed";

    public static final String JOB_EXPIRED = "job.expired";

    public static final String ERROR_MALFORMED_BODY = "error.malformed_body";
    public static final String ERROR_MISSING_PARAMETER = "error.missing_parameter";
    public static final String ERROR_INVALID_VALUE = "error.invalid_value";
    public static final String ERROR_ENUM_INVALID = "error.enum.invalid";
    public static final String ERROR_INTERNAL = "error.internal";

    public static final String ERROR_OPTIMISTIC_LOCK = "error.optimistic_lock";

    public static final String ERROR_PESSIMISTIC_LOCK = "error.pessimistic_lock";

    public static final String ERROR_TIMEOUT_LOCK = "error.timeout_lock";

    public static final String ERROR_ENTITY_ALREADY_DELETED = "error.entity_already_deleted";

    // ===== Success =====
    public static final String CATEGORY_DELETED_SUCCESS = "category.deleted.success";
    public static final String JOB_DELETED_SUCCESS = "job.deleted.success";
    public static final String COMPANY_DELETED_SUCCESS = "company.deleted.success";
    public static final String RESUME_DELETED_SUCCESS = "resume.deleted.success";

    public static final String VALIDATION_EMAIL_INVALID = "validation.email.invalid";
    public static final String VALIDATION_URL_INVALID = "validation.url.invalid";
    public static final String VALIDATION_REQUIRED = "validation.required";
    public static final String VALIDATION_NOT_NULL = "validation.not_null";
    public static final String VALIDATION_MIN_LENGTH = "validation.min_length";
    public static final String VALIDATION_MAX_LENGTH = "validation.max_length";
    public static final String VALIDATION_MIN = "validation.min";
    public static final String VALIDATION_MAX = "validation.max";
    public static final String VALIDATION_POSITIVE = "validation.positive";
}

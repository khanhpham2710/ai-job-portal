package com.khanh.job.exception;

import com.khanh.job.common.MessageConstant;
import com.khanh.job.domain.enums.EnumValidationType;
import com.khanh.job.utils.EnumHelper;
import com.khanh.job.utils.ErrorMessageResolver;
import com.khanh.job.utils.validator.EnumValidator;
import feign.RetryableException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import jakarta.persistence.LockTimeoutException;
import jakarta.persistence.OptimisticLockException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.net.SocketTimeoutException;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.NonUniqueObjectException;
import org.hibernate.PessimisticLockException;
import org.jspecify.annotations.Nullable;
import org.springframework.cloud.client.circuitbreaker.NoFallbackAvailableException;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import tools.jackson.databind.exc.InvalidFormatException;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {
    private final Environment environment;
    private final ErrorMessageResolver errorMessageResolver;

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse<Set<String>> handleBodyValidation(MethodArgumentNotValidException ex) {
        Set<String> errors = new LinkedHashSet<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.add(error.getField() + ": " + validationMessage(error));
        }
        return ErrorResponse.error(errors);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse<Set<String>> handleMethodValidation(HandlerMethodValidationException ex) {
        Set<String> errors = new LinkedHashSet<>();
        ex.getParameterValidationResults().forEach(result -> {
            String name = Objects.requireNonNullElse(result.getMethodParameter().getParameterName(), "");
            result.getResolvableErrors()
                    .forEach(e -> errors.add(name + ": "
                            + Objects.requireNonNullElse(
                                    e.getDefaultMessage(), msg(MessageConstant.ERROR_INVALID_VALUE))));
        });
        return ErrorResponse.error(errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse<Set<String>> handleConstraintViolation(ConstraintViolationException ex) {
        Set<String> errors = new LinkedHashSet<>();
        for (ConstraintViolation<?> v : ex.getConstraintViolations()) {
            errors.add(v.getPropertyPath() + ": " + v.getMessage());
        }
        return ErrorResponse.error(errors);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse<String> handleMissingParam(MissingServletRequestParameterException ex) {
        return ErrorResponse.error(msg(MessageConstant.ERROR_MISSING_PARAMETER, ex.getParameterName()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse<Set<String>> handleUnreadable(HttpMessageNotReadableException ex) {
        Set<String> errors = new LinkedHashSet<>();
        for (Throwable t = ex; t != null; t = t.getCause()) {
            if (t instanceof InvalidFormatException ife
                    && ife.getTargetType() != null
                    && ife.getTargetType().isEnum()) {
                String field =
                        ife.getPath().isEmpty() ? "" : ife.getPath().getLast().getPropertyName();
                errors.add(field
                        + ": "
                        + msg(
                                MessageConstant.ERROR_ENUM_INVALID,
                                String.valueOf(ife.getValue()),
                                EnumHelper.acceptedValues(ife.getTargetType(), EnumValidationType.NAME)));
            }
        }

        if (errors.isEmpty()) {
            errors.add(msg(MessageConstant.ERROR_MALFORMED_BODY));
        }

        return ErrorResponse.error(errors);
    }

    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorResponse<String> handleAuthentication(AuthenticationException ex) {
        return ErrorResponse.error(msg(MessageConstant.ERROR_UNAUTHENTICATED));
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorResponse<String> handleAccessDenied(AccessDeniedException ex) {
        return ErrorResponse.error(msg(MessageConstant.ERROR_FORBIDDEN));
    }

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse<String> handleNotFound(NotFoundException ex) {
        // ex.getMessage() có thể là message key (được dịch) hoặc text thường (giữ nguyên)
        String key = Objects.requireNonNullElse(ex.getMessage(), MessageConstant.ERROR_RESOURCE_NOT_FOUND);
        return ErrorResponse.error(msg(key));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse<String> handleConflict(IllegalArgumentException ex) {
        String key = Objects.requireNonNullElse(ex.getMessage(), MessageConstant.ERROR_CONFLICT);
        return ErrorResponse.error(msg(key));
    }

    @ExceptionHandler(IllegalAccessError.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorResponse<String> handleAccessError(IllegalAccessError ex) {
        return ErrorResponse.error(msg(MessageConstant.ERROR_FORBIDDEN));
    }

    @ExceptionHandler(RemoteServiceException.class)
    public ResponseEntity<ErrorResponse<Object>> handleRemote(RemoteServiceException ex) {
        Object body = ex.getBody();

        if (body == null || (body instanceof String str && str.isBlank())) {
            body = msg(MessageConstant.ERROR_INTERNAL);
        }

        return ResponseEntity.status(ex.getStatus())
                .contentType(MediaType.APPLICATION_JSON)
                .body(ErrorResponse.error(body));
    }

    @ExceptionHandler({NoFallbackAvailableException.class, CallNotPermittedException.class, RetryableException.class})
    public ResponseEntity<ErrorResponse<Object>> handleUnavailable(Exception ex) {
        if (ex.getCause() instanceof RemoteServiceException rse) {
            return handleRemote(rse);
        }

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ErrorResponse.error(msg(MessageConstant.ERROR_SERVICE_UNAVAILABLE)));
    }

    @ExceptionHandler({OptimisticLockingFailureException.class, OptimisticLockException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse<String> handleOptimisticLock(Exception ex) {
        return ErrorResponse.error(msg(MessageConstant.ERROR_OPTIMISTIC_LOCK));
    }

    @ExceptionHandler(EntityAlreadyDeletedException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse<String> handleAlreadyDeleted(EntityAlreadyDeletedException ex) {
        return ErrorResponse.error(msg(MessageConstant.ERROR_ENTITY_ALREADY_DELETED));
    }

    @ExceptionHandler({PessimisticLockingFailureException.class, PessimisticLockException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse<String> handlePessimisticLock(Exception ex) {
        return ErrorResponse.error(msg(MessageConstant.ERROR_PESSIMISTIC_LOCK));
    }

    @ExceptionHandler({LockTimeoutException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse<String> handlePessimisticLock(LockTimeoutException ex) {
        return ErrorResponse.error(msg(MessageConstant.ERROR_TIMEOUT_LOCK));
    }

    @ExceptionHandler(DuplicateKeyException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse<String> handleDuplicateKey(DuplicateKeyException ex) {
        if (ex.getCause() instanceof NonUniqueObjectException nue) {
            String entityName = nue.getEntityName();
            String simpleName = entityName.substring(entityName.lastIndexOf('.') + 1);

            return ErrorResponse.error(
                    msg(MessageConstant.ERROR_ENTITY_ALREADY_EXISTS, simpleName, String.valueOf(nue.getIdentifier())));
        }

        return ErrorResponse.error(Objects.requireNonNullElse(ex.getMessage(), msg(MessageConstant.ERROR_CONFLICT)));
    }

    @ExceptionHandler(HttpException.class)
    public ResponseEntity<ErrorResponse<String>> handleHttpException(HttpException ex) {
        String message = ex.getMessage() != null ? ex.getMessage() : MessageConstant.ERROR_INTERNAL;

        return ResponseEntity.status(ex.getStatus()).body(ErrorResponse.error(msg(message)));
    }

    @ExceptionHandler(ValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse<String> handleValidation(ValidationException ex) {
        String message = ex.getMessage() != null ? ex.getMessage() : MessageConstant.ERROR_INTERNAL;

        return ErrorResponse.error(msg(message));
    }

    @ExceptionHandler(SocketTimeoutException.class)
    @ResponseStatus(HttpStatus.REQUEST_TIMEOUT)
    public ErrorResponse<String> handleSocketTimeout(SocketTimeoutException ex) {
        String message = ex.getMessage();

        return ErrorResponse.error(message != null ? message : "Service timeout");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse<String> handleException(Exception ex) {
        boolean isDev = environment.acceptsProfiles(Profiles.of("dev"));

        if (isDev) {
            Throwable cause = ex.getCause();

            String errorType = cause != null
                    ? cause.getClass().getSimpleName()
                    : ex.getClass().getSimpleName();

            String message = ex.getMessage() != null ? ex.getMessage() : "No error message available";

            return ErrorResponse.error(errorType + ": " + message);
        }

        return ErrorResponse.error(msg(MessageConstant.ERROR_INTERNAL));
    }

    /**
     * Dịch key theo locale của request; thiếu key thì trả lại chính chuỗi đó.
     */
    private String msg(String key, Object @Nullable ... args) {
        return errorMessageResolver.msg(key, args);
    }

    private String validationMessage(FieldError fe) {
        String code = fe.getCode();
        String field = fe.getField();
        if (code == null) {
            return Objects.requireNonNullElse(fe.getDefaultMessage(), msg(MessageConstant.ERROR_INVALID_VALUE));
        }

        Map<String, Object> attrs = fe.contains(ConstraintViolation.class)
                ? fe.unwrap(ConstraintViolation.class).getConstraintDescriptor().getAttributes()
                : Map.of();

        return switch (code) {
            case "NotBlank", "NotNull", "NotEmpty" -> msg(MessageConstant.VALIDATION_REQUIRED, field);
            case "Email" -> msg(MessageConstant.VALIDATION_EMAIL_INVALID, field);
            case "Size" -> sizeMessage(field, attrs);
            case "Min" -> msg(MessageConstant.VALIDATION_MIN, field, attr(attrs));
            case "Max" -> msg(MessageConstant.VALIDATION_MAX, field, attr(attrs));
            case "Positive" -> msg(MessageConstant.VALIDATION_POSITIVE, field);
            case "Url" -> msg(MessageConstant.VALIDATION_URL_INVALID, field);
            case "EnumValidator" -> enumMessage(fe, attrs);
            default -> Objects.requireNonNullElse(fe.getDefaultMessage(), msg(MessageConstant.ERROR_INVALID_VALUE));
        };
    }

    private static Object attr(Map<String, Object> attrs) {
        return Objects.requireNonNullElse(attrs.get("value"), "");
    }

    private String sizeMessage(String field, Map<String, Object> attrs) {
        List<String> parts = new ArrayList<>();
        if (attrs.get("min") instanceof Integer min && min > 0) {
            parts.add(msg(MessageConstant.VALIDATION_MIN_LENGTH, field, min));
        }
        if (attrs.get("max") instanceof Integer max && max < Integer.MAX_VALUE) {
            parts.add(msg(MessageConstant.VALIDATION_MAX_LENGTH, field, max));
        }
        return parts.isEmpty() ? msg(MessageConstant.ERROR_INVALID_VALUE) : String.join("; ", parts);
    }

    private String enumMessage(FieldError fe, Map<String, Object> attrs) {
        Object rejected = fe.getRejectedValue();

        Class<?> enumType = null;
        if (attrs.get("enumClass") instanceof Class<?> c && c != EnumValidator.Unspecified.class) {
            enumType = c;
        } else if (rejected instanceof Enum<?> e) {
            enumType = e.getDeclaringClass();
        }

        if (enumType == null) {
            return msg(MessageConstant.ERROR_INVALID_VALUE);
        }

        EnumValidationType type =
                attrs.get("enumValidationType") instanceof EnumValidationType t ? t : EnumValidationType.NAME;

        return msg(
                MessageConstant.ERROR_ENUM_INVALID,
                String.valueOf(rejected),
                EnumHelper.acceptedValues(enumType, type));
    }
}

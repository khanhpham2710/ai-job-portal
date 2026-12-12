package com.khanh.job.exception;

import java.util.UUID;
import org.springframework.dao.NonTransientDataAccessException;

public class DuplicateIdException extends NonTransientDataAccessException {
    public DuplicateIdException(Class<?> type, UUID id) {
        super("%s with id %s is duplicated!".formatted(type.getSimpleName(), id));
    }
}

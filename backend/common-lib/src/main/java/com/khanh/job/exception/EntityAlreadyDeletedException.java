package com.khanh.job.exception;

import java.util.UUID;
import org.springframework.dao.NonTransientDataAccessException;

public class EntityAlreadyDeletedException extends NonTransientDataAccessException {

    public EntityAlreadyDeletedException(Class<?> type, UUID id) {
        super("%s with id %s is already deleted!".formatted(type.getSimpleName(), id));
    }
}

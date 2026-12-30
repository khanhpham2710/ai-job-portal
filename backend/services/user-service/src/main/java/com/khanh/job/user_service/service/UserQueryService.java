package com.khanh.job.user_service.service;

import com.khanh.job.user_service.entity.UserEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import org.jspecify.annotations.NonNull;

public interface UserQueryService {
    Optional<UserEntity> findByEmail(String email);

    UserEntity findByEmailOrElseThrow(String email);

    boolean existsByEmail(String email);

    Optional<UserEntity> findById(UUID id);

    @NonNull UserEntity findCurrentUser();

    List<UserEntity> findByIds(@NonNull List<UUID> ids);

    Optional<UserEntity> findByEmailWithRoles(String email);

    Stream<String> streamAllEmails();
}

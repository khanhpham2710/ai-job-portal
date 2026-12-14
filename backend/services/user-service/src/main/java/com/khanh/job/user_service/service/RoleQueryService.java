package com.khanh.job.user_service.service;

import com.khanh.job.domain.enums.user.UserRole;
import com.khanh.job.user_service.entity.Role;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoleQueryService {
    Optional<Role> findByEnum(UserRole userRole);

    List<Role> findByEnum(List<UserRole> userRoles);

    List<Role> findAll();

    List<Role> findByUserId(UUID userId);
}

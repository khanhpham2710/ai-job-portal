package com.khanh.job.user_service.service.impl;

import com.khanh.job.domain.enums.user.UserRole;
import com.khanh.job.user_service.entity.Role;
import com.khanh.job.user_service.entity.specifications.RoleSpecification;
import com.khanh.job.user_service.repository.RoleRepository;
import com.khanh.job.user_service.service.RoleQueryService;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoleQueryServiceImpl implements RoleQueryService {
    private final RoleRepository roleRepository;

    @Override
    public Optional<Role> findByEnum(UserRole userRole) {
        return roleRepository.findOneActive(RoleSpecification.byEnum(userRole));
    }

    @Override
    public List<Role> findByEnum(List<UserRole> userRoles) {
        return roleRepository.findAll(RoleSpecification.byEnums(userRoles));
    }

    @Override
    public List<Role> findAll() {
        return roleRepository.findAllActive();
    }

    @Override
    public List<Role> findByUserId(UUID userId) {
        return roleRepository.findAllActive(
                RoleSpecification.byUserId(userId).and(RoleSpecification.fetchPermissions()));
    }
}

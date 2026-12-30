package com.khanh.job.user_service.service.impl;

import com.khanh.job.common.AppUserPrincipal;
import com.khanh.job.common.MessageConstant;
import com.khanh.job.domain.BaseEntity_;
import com.khanh.job.domain.enums.user.UserStatus;
import com.khanh.job.exception.HttpException;
import com.khanh.job.exception.NotFoundException;
import com.khanh.job.user_service.entity.Permission;
import com.khanh.job.user_service.entity.Role;
import com.khanh.job.user_service.entity.UserEntity;
import com.khanh.job.user_service.entity.specifications.UserSpecification;
import com.khanh.job.user_service.repository.UserRepository;
import com.khanh.job.user_service.service.UserQueryService;
import com.khanh.job.utils.BaseSpecification;
import com.khanh.job.utils.CurrentUser;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.repository.query.FluentQuery;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserQueryServiceImpl implements UserQueryService {
    private final UserRepository userRepository;

    public Optional<UserEntity> findByEmail(String email) {
        return userRepository.findOneActive(UserSpecification.hasEmail(email));
    }

    public UserEntity findByEmailOrElseThrow(String email) {
        UserEntity user = findByEmailWithRoles(email)
                .orElseThrow(() -> new NotFoundException(MessageConstant.ERROR_USER_NOT_FOUND));

        if (UserStatus.LOCKED.equals(user.getStatus())) {
            throw new HttpException(HttpStatus.LOCKED, "User is locked");
        }

        if (!user.isEmailVerified()) {
            throw new BadCredentialsException("Please verify your email before logging in.");
        }

        if (UserStatus.INACTIVE.equals(user.getStatus())) {
            throw new BadCredentialsException("User is not active");
        }

        return user;
    }

    public boolean existsByEmail(String email) {
        return userRepository.exists(UserSpecification.hasEmail(email));
    }

    public Optional<UserEntity> findById(UUID id) {
        return userRepository.findOneActive(id);
    }

    @Override
    public @NonNull UserEntity findCurrentUser() throws NotFoundException {
        AppUserPrincipal currentUser = CurrentUser.getCurrentUser();

        if (currentUser == null) {
            throw new NotFoundException(MessageConstant.ERROR_USER_NOT_FOUND);
        }

        return this.findById(currentUser.userId())
                .orElseThrow(() -> new NotFoundException(MessageConstant.ERROR_USER_NOT_FOUND));
    }

    @Override
    public List<UserEntity> findByIds(@NonNull List<UUID> ids) {
        return userRepository.findAllActiveByIds(ids);
    }

    @Override
    public Optional<UserEntity> findByEmailWithRoles(String email) {
        return userRepository.findOneActive(
                UserSpecification.hasEmail(email).and((root, query, cb) -> {
                    Join<UserEntity, Role> roleJoin = root.join("roles", JoinType.LEFT);

                    Join<Role, Permission> permissionJoin = roleJoin.join("permissions", JoinType.LEFT);

                    root.fetch("roles", JoinType.LEFT).fetch("permissions", JoinType.LEFT);

                    Predicate roleActive = BaseSpecification.activePredicate(roleJoin.get(BaseEntity_.DELETED_AT), cb);

                    Predicate permissionActive =
                            BaseSpecification.activePredicate(permissionJoin.get(BaseEntity_.DELETED_AT), cb);

                    return cb.and(roleActive, permissionActive);
                }),
                "roles",
                "roles.permissions");
    }

    @Override
    public Stream<String> streamAllEmails() {
        Specification<UserEntity> all = Specification.unrestricted();

        return userRepository
                .findBy(all, FluentQuery.FetchableFluentQuery::stream)
                .map(UserEntity::getEmail);
    }
}

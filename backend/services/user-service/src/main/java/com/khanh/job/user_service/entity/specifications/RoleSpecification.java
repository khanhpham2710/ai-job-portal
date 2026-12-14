package com.khanh.job.user_service.entity.specifications;

import com.khanh.job.domain.BaseEntity_;
import com.khanh.job.domain.enums.user.UserRole;
import com.khanh.job.user_service.entity.Role;
import com.khanh.job.user_service.entity.Role_;
import com.khanh.job.user_service.entity.UserEntity;
import com.khanh.job.user_service.entity.UserEntity_;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public class RoleSpecification {
    public static Specification<Role> byEnum(UserRole userRole) {
        return (root, query, cb) -> cb.equal(root.get(Role_.NAME), userRole);
    }

    public static Specification<Role> byEnums(List<UserRole> userRoles) {
        return (root, query, cb) -> root.get(Role_.NAME).in(userRoles);
    }

    public static Specification<Role> byUserId(UUID userId) {
        return (root, query, cb) -> {
            Subquery<UUID> sub = query.subquery(UUID.class);
            Root<UserEntity> user = sub.from(UserEntity.class);
            Join<UserEntity, Role> userRoles = user.join(UserEntity_.ROLES);

            sub.select(userRoles.get(BaseEntity_.ID)).where(cb.equal(user.get(BaseEntity_.ID), userId));

            return root.get(BaseEntity_.ID).in(sub);
        };
    }

    public static Specification<Role> fetchPermissions() {
        return (root, query, cb) -> {
            boolean isCount = query.getResultType() == Long.class || query.getResultType() == long.class;
            if (!isCount) {
                root.fetch(Role_.PERMISSIONS, JoinType.LEFT);
                query.distinct(true);
            }
            return cb.conjunction();
        };
    }
}

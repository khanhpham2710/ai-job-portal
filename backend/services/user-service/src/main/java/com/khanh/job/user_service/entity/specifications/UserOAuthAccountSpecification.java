package com.khanh.job.user_service.entity.specifications;

import com.khanh.job.domain.BaseEntity_;
import com.khanh.job.domain.enums.user.OAuthProvider;
import com.khanh.job.user_service.entity.*;
import jakarta.persistence.criteria.JoinType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public class UserOAuthAccountSpecification {
    public static Specification<UserOAuthAccount> byUserId(UUID userId) {
        return (root, query, cb) -> cb.equal(root.get(UserOAuthAccount_.user).get(BaseEntity_.ID), userId);
    }

    public static Specification<UserOAuthAccount> byProviderUserId(String providerUserId) {
        return (root, query, cb) -> cb.equal(root.get(UserOAuthAccount_.PROVIDER_USER_ID), providerUserId);
    }

    public static Specification<UserOAuthAccount> byProvider(List<OAuthProvider> providers) {
        return (root, query, cb) -> root.get(UserOAuthAccount_.provider).in(providers);
    }

    public static Specification<UserOAuthAccount> fetchUserAuthorities() {
        return (root, query, criteriaBuilder) -> {
            root.fetch(UserOAuthAccount_.USER, JoinType.LEFT)
                    .fetch(UserEntity_.ROLES, JoinType.LEFT)
                    .fetch(Role_.PERMISSIONS, JoinType.LEFT);

            query.distinct(true);

            return criteriaBuilder.conjunction();
        };
    }
}

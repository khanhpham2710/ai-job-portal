package com.khanh.job.user_service.entity.specifications;

import com.khanh.job.user_service.entity.UserEntity_;
import com.khanh.job.user_service.entity.UserSession;
import com.khanh.job.user_service.entity.UserSession_;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public class UserSessionSpecification {
    public static Specification<UserSession> belongsToUser(UUID userId) {
        return (root, query, cb) -> cb.equal(root.get(UserSession_.user).get(UserEntity_.id), userId);
    }

    public static Specification<UserSession> notRevoked() {
        return (root, query, cb) -> cb.isNull(root.get(UserSession_.revokedAt));
    }

    public static Specification<UserSession> notExpired(Instant now) {
        return (root, query, cb) -> cb.greaterThan(root.get(UserSession_.expireAt), now);
    }

    public static Specification<UserSession> active(UUID userId, Instant now) {
        return belongsToUser(userId).and(notRevoked()).and(notExpired(now));
    }
}

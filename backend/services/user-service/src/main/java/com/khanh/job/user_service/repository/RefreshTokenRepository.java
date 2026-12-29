package com.khanh.job.user_service.repository;

import com.khanh.job.user_service.entity.RefreshToken;
import com.khanh.job.user_service.entity.UserEntity;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "3000"))
    Optional<RefreshToken> findWithLockByTokenHash(String tokenHash);

    @Modifying
    @Query(
            "update RefreshToken rt set rt.revokedAt = CURRENT_TIMESTAMP where rt.session.user = :user and rt.revokedAt IS NULL")
    void revokeAllUserTokens(UserEntity user);

    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.revokedAt < :now or rt.expiredAt < :now")
    void deleteExpiredAndRevokedTokens(Instant now);
}

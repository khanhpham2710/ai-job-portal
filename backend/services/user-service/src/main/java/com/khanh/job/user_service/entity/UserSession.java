package com.khanh.job.user_service.entity;

import com.khanh.job.utils.CustomUUID;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import lombok.*;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Table(
        name = UserSession.TABLE,
        indexes = {@Index(name = "idx_user_session_user_id", columnList = "user_id")})
@EntityListeners(AuditingEntityListener.class)
public class UserSession {
    public static final String TABLE = "user_sessions";

    @Id
    @CustomUUID
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private UserEntity user;

    @Column(length = 512, updatable = false)
    private @Nullable String deviceInfo;

    @Column(length = 45, updatable = false)
    private @Nullable String ipAddress;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private @Nullable Instant lastUsedAt;

    @Column(nullable = false, updatable = false)
    private Instant expireAt;

    private @Nullable Instant revokedAt;

    public void revoke(Instant at) {
        if (this.revokedAt == null) {
            this.revokedAt = at;
        }
    }

    public boolean isActive(Instant now) {
        return revokedAt == null && expireAt.isAfter(now);
    }
}

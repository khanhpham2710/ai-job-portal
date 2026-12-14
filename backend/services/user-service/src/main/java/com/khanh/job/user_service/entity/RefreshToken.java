package com.khanh.job.user_service.entity;

import com.khanh.job.utils.CustomUUID;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import lombok.*;
import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Table(
        name = RefreshToken.TABLE,
        indexes = {
            @Index(name = "idx_refresh_token_session_id", columnList = "session_id"),
            @Index(name = "uk_refresh_token_hash", columnList = "token_hash", unique = true)
        })
@EntityListeners(AuditingEntityListener.class)
public class RefreshToken {
    public static final String TABLE = "refresh_token";

    @Id
    @CustomUUID
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false, updatable = false)
    private UserSession session;

    @Column(name = "token_hash", nullable = false, length = 64, updatable = false)
    private String tokenHash;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false, updatable = false)
    private Instant expiredAt;

    private @Nullable Instant consumedAt;

    private @Nullable Instant revokedAt;

    private UUID replacedById;
}

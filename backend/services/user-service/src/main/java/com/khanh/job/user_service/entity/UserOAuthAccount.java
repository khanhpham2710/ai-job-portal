package com.khanh.job.user_service.entity;

import com.khanh.job.domain.BaseEntity;
import com.khanh.job.domain.enums.user.OAuthProvider;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = UserOAuthAccount.TABLE,
        uniqueConstraints = {
            @UniqueConstraint(
                    name = "uk_provider_user",
                    columnNames = {"provider", "provider_user_id"})
        })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserOAuthAccount extends BaseEntity {
    public static final String TABLE = "user_oauth_accounts";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OAuthProvider provider;

    @Column(name = "provider_user_id", nullable = false)
    private String providerUserId;

    private String email;

    private String name;

    private String picture;
}

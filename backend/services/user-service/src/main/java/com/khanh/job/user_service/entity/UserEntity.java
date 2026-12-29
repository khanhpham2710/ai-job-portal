package com.khanh.job.user_service.entity;

import com.khanh.job.domain.BaseEntity;
import com.khanh.job.domain.enums.user.UserStatus;
import com.khanh.job.user_service.dto.dao.AuthoritiesDTO;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Stream;
import lombok.*;
import org.hibernate.Hibernate;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = UserEntity.TABLE)
public class UserEntity extends BaseEntity {
    public static final String TABLE = "users";

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true)
    private String email;

    private @Nullable String phone;

    private @Nullable String profileImage;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private UserStatus status = UserStatus.ACTIVE;

    @JdbcTypeCode(SqlTypes.TIMESTAMP_UTC)
    private @Nullable Instant lastLogin;

    @JdbcTypeCode(SqlTypes.TIMESTAMP_UTC)
    private @Nullable Instant suspendedAt;

    @OneToMany(mappedBy = "candidate")
    @Builder.Default
    private List<Resume> resumes = new ArrayList<>();

    @Column(nullable = false)
    @Builder.Default
    @ColumnDefault("false")
    private boolean emailVerified = false;

    @Column(nullable = false)
    @Builder.Default
    @ColumnDefault("0")
    private int failedLoginAttempts = 0;

    @JdbcTypeCode(SqlTypes.TIMESTAMP)
    private @Nullable LocalDateTime lockExpiresAt;

    @ColumnDefault("false")
    @Builder.Default
    private boolean mfaEnabled = false;

    private @Nullable String mfaSecret;

    public UserDetails toUserDetail(Collection<GrantedAuthority> authorities) {
        return User.withUsername(email)
                .password(password)
                .authorities(authorities)
                .disabled(!UserStatus.ACTIVE.equals(status))
                .accountLocked(UserStatus.SUSPENDED.equals(status))
                .build();
    }

    public static AuthoritiesDTO getAuthorities(Collection<Role> roles) {
        if (!Hibernate.isInitialized(roles)) {
            throw new IllegalArgumentException("User roles must initialized");
        }

        List<String> roleNames =
                roles.stream().map(role -> role.getName().toString()).toList();

        List<String> permissionCodes = roles.stream()
                .peek(role -> {
                    if (!Hibernate.isInitialized(role.getPermissions())) {
                        throw new IllegalStateException("Role permissions must be initialized");
                    }
                })
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getCode)
                .distinct()
                .toList();

        List<GrantedAuthority> allAuthorities = Stream.concat(roleNames.stream(), permissionCodes.stream())
                .map(SimpleGrantedAuthority::new)
                .map(authority -> (GrantedAuthority) authority)
                .toList();

        return new AuthoritiesDTO(roleNames, permissionCodes, allAuthorities);
    }
}

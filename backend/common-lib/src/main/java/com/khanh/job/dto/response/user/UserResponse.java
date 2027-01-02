package com.khanh.job.dto.response.user;

import com.khanh.job.domain.enums.user.UserRole;
import com.khanh.job.domain.enums.user.UserStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private UUID id;
    private String fullName;
    private String email;
    private @Nullable String phone;
    private @Nullable String profileImage;
    private List<UserRole> roles;
    private UserStatus status;
    private @Nullable Instant lastLogin;
}

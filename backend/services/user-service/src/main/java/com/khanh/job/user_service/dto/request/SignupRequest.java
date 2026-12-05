package com.khanh.job.user_service.dto.request;

import com.khanh.job.domain.enums.user.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NonNull;
import org.jspecify.annotations.Nullable;

@Data
public class SignupRequest {

    @NotBlank private @NonNull String fullName;

    @Email @NotBlank private @NonNull String email;

    @NotBlank private @NonNull String password;

    private @Nullable String phone;

    @NotNull private @NonNull UserRole role;
}

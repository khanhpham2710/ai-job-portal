package com.khanh.job.user_service.dto.request;

import com.khanh.job.domain.enums.user.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Data;
import lombok.NonNull;
import org.jspecify.annotations.Nullable;

@Data
public class SignupRequest {

    @NotBlank private @NonNull String fullName;

    @Email @NotBlank private @NonNull String email;

    @NotBlank private @NonNull String password;

    private @Nullable String phone;

    @NotEmpty private @NonNull List<UserRole> roles = List.of();
}

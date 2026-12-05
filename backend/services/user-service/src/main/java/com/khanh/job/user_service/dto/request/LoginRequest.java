package com.khanh.job.user_service.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.NonNull;

@Data
@NoArgsConstructor
@SuppressWarnings("NullAway.Init")
public class LoginRequest {

    @Email @NotBlank private @NonNull String email;

    @NotBlank private @NonNull String password;
}

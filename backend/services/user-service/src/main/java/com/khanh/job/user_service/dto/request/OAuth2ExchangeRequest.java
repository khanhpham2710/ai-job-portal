package com.khanh.job.user_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@AllArgsConstructor
@SuppressWarnings("NullAway.Init")
public class OAuth2ExchangeRequest {
    @NotBlank private String code;
}

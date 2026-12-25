package com.khanh.job.company_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;
import lombok.Data;

@Data
@SuppressWarnings("NullAway.Init")
public class SaveJobRequest {
    @NotBlank private UUID jobId;
}

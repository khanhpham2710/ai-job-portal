package com.khanh.job.application_service.dto.request;

import com.khanh.job.domain.enums.application.ApplicationStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Data;
import org.jspecify.annotations.Nullable;

@SuppressWarnings("NullAway.Init")
public class ApplicationRequest {

    @Data
    public static class CreateApplicationRequest {

        @NotNull(message = "Job ID is required") private UUID jobId;

        @Nullable private UUID resumeId;

        @Size(max = 3000, message = "Cover letter must not exceed 3000 characters") private String coverLetter;

        @DecimalMin(value = "0.0", message = "Expected salary must not be negative") private BigDecimal expectedSalary;

        private LocalDate availableFrom;
    }

    @Data
    public static class WithdrawApplicationRequest {

        private String reason;
    }

    @Data
    public static class UpdateApplicationStatusRequest {

        private ApplicationStatus status;
    }
}

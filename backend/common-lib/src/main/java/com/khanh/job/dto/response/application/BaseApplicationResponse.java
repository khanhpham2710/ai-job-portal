package com.khanh.job.dto.response.application;

import com.khanh.job.domain.enums.application.ApplicationStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BaseApplicationResponse {
    private @Nullable UUID id;
    private @Nullable UUID candidateId;

    private @Nullable UUID jobId;
    private @Nullable UUID companyId;

    private @Nullable ApplicationStatus status;

    private @Nullable UUID resumeId;
    private @Nullable String coverLetter;

    private @Nullable BigDecimal expectedSalary;
    private @Nullable LocalDate availableFrom;

    private @Nullable Boolean isStarred;

    private @Nullable LocalDateTime withdrawnAt;
    private @Nullable String withdrawnReason;

    private @Nullable LocalDateTime appliedAt;
    private @Nullable LocalDateTime updatedAt;
}

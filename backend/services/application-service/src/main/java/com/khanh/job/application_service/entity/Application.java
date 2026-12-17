package com.khanh.job.application_service.entity;

import com.khanh.job.domain.BaseEntity;
import com.khanh.job.domain.enums.application.ApplicationStatus;
import com.khanh.job.domain.enums.application.Temp;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;

@Entity
@Setter
@Getter
@Builder
@RequiredArgsConstructor
@AllArgsConstructor
@Table(name = Application.TABLE)
public class Application extends BaseEntity {
    public static final String TABLE = "applications";

    @Column(nullable = false, updatable = false)
    private UUID jobId;

    @Column(nullable = false, updatable = false)
    private UUID candidateId;

    @Column(nullable = false)
    private Long resumeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ApplicationStatus status = ApplicationStatus.PENDING;

    private Temp temp = Temp.TEMP;

    private String coverLetter;

    private BigDecimal expectedSalary;

    private LocalDate availableFrom;

    private Boolean isStarred = false;

    private LocalDateTime withdrawnAt;

    private String withdrawnReason;
}

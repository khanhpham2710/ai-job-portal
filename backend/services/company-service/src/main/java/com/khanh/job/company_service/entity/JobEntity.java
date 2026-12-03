package com.khanh.job.company_service.entity;

import com.khanh.job.company_service.entity.embeddable.JobLocation;
import com.khanh.job.company_service.entity.embeddable.SalaryRange;
import com.khanh.job.domain.BaseEntity;
import com.khanh.job.domain.enums.company.ExperienceLevel;
import com.khanh.job.domain.enums.company.JobStatus;
import com.khanh.job.domain.enums.company.WorkMode;
import com.khanh.job.domain.enums.user.JobType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.jspecify.annotations.Nullable;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = JobEntity.TABLE)
public class JobEntity extends BaseEntity {
    public static final String TABLE = "jobs";

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private String requirements;

    private @Nullable String responsibilities;

    private @Nullable String benefits;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyEntity company;

    @ManyToOne
    private JobCategory category;

    @Embedded
    private JobLocation location;

    @Embedded
    private SalaryRange salaryRange;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JobType jobType;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private WorkMode workMode;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ExperienceLevel experienceLevel;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private JobStatus status = JobStatus.DRAFT;

    @Builder.Default
    @ColumnDefault("1")
    private Integer openings = 1;

    private @Nullable LocalDate applicationDeadline;

    private @Nullable LocalDate expiresAt;

    private @Nullable LocalDateTime publishedAt;

    private @Nullable LocalDateTime closedAt;

    @Transient
    public Boolean isActive() {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        return status == JobStatus.OPEN
                && publishedAt != null
                && !publishedAt.isAfter(now)
                && closedAt == null
                && (applicationDeadline == null
                || !applicationDeadline.isBefore(today))
                && (expiresAt == null
                || !expiresAt.isBefore(today));
    }
}

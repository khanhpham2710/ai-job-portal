package com.khanh.job.dto.response.company;

import com.khanh.job.domain.enums.company.ExperienceLevel;
import com.khanh.job.domain.enums.company.JobStatus;
import com.khanh.job.domain.enums.company.WorkMode;
import com.khanh.job.domain.enums.user.JobType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@NoArgsConstructor
@Getter
@Setter
public class BaseJobResponse {
    private @Nullable UUID id;
    private @Nullable String title;
    private @Nullable String description;
    private @Nullable String requirements;
    private @Nullable String responsibilities;
    private @Nullable String benefits;

    private @Nullable UUID companyId;
    private @Nullable UUID employerId;

    // Location
    private @Nullable String address;
    private @Nullable String city;
    private @Nullable String state;
    private @Nullable String country;
    private @Nullable String zipCode;

    // Salary
    private @Nullable BigDecimal minSalary;
    private @Nullable BigDecimal maxSalary;


    // Classification
    private @Nullable JobType jobType;
    private @Nullable WorkMode workMode;
    private @Nullable ExperienceLevel experienceLevel;
    private @Nullable JobStatus status;

    // Posting details
    private @Nullable Integer openings;
    private @Nullable LocalDate applicationDeadline;
    private @Nullable LocalDate expiresAt;
    private @Nullable Boolean active;


    // Timestamps
    private @Nullable LocalDateTime createdAt;
    private @Nullable LocalDateTime updatedAt;
    private @Nullable LocalDateTime publishedAt;
    private @Nullable LocalDateTime closedAt;
}

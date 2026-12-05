package com.khanh.job.company_service.dto.response;

import com.khanh.job.domain.enums.company.ExperienceLevel;
import com.khanh.job.domain.enums.company.JobStatus;
import com.khanh.job.domain.enums.company.WorkMode;
import com.khanh.job.domain.enums.user.JobType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@SuppressWarnings("NullAway.Init")
public class JobSearchResponse {
    private UUID id;
    private String title;
    private String description;
    private String requirements;

    private String responsibilities;
    private String benefits;

    private UUID companyId;
    private UUID employerId;

    // Location
    private String address;
    private String city;
    private String state;
    private String country;
    private String zipCode;

    // Salary
    private BigDecimal minSalary;
    private BigDecimal maxSalary;

    // Classification
    private JobType jobType;
    private WorkMode workMode;
    private ExperienceLevel experienceLevel;
    private JobStatus status;

    // Posting details
    private Integer openings;
    private LocalDate applicationDeadline;
    private LocalDate expiresAt;

    private LocalDateTime publishedAt;

    private String companyName;
    private String categoryName;
}

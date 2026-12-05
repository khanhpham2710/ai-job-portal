package com.khanh.job.company_service.dto.request;

import com.khanh.job.common.MessageConstant;
import com.khanh.job.domain.enums.company.ExperienceLevel;
import com.khanh.job.domain.enums.company.WorkMode;
import com.khanh.job.domain.enums.user.JobType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobRequest {

    @NotBlank private String title;

    @NotBlank private String description;

    private String requirements;
    private String responsibilities;
    private String benefits;

    @NotNull private UUID companyId;

    @NotNull private UUID categoryId;

    // -------------------------------------------------------
    // Location — flattened for simpler API surface
    // -------------------------------------------------------

    private String address;
    private String city;
    private String state;
    private String country;
    private String zipCode;

    // -------------------------------------------------------
    // Salary — flattened for simpler API surface
    // -------------------------------------------------------

    @DecimalMin(value = "0.0", message = "Min salary must not be negative") private BigDecimal minSalary;

    @DecimalMin(value = "0.0", message = "Max salary must not be negative") private BigDecimal maxSalary;

    // -------------------------------------------------------
    // Classification
    // -------------------------------------------------------

    @NotNull private JobType jobType;

    @NotNull private WorkMode workMode;

    @NotNull private ExperienceLevel experienceLevel;

    // -------------------------------------------------------
    // Posting details
    // -------------------------------------------------------

    @Min(value = 1, message = MessageConstant.VALIDATION_MIN) private Integer openings = 1;

    private LocalDate applicationDeadline;
    private LocalDate expiresAt;
    private LocalDate publishedAt;
}

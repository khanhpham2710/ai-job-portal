package com.khanh.job.dto.response.user;

import com.khanh.job.domain.enums.user.JobType;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkExperienceResponse {

    private UUID id;
    private @Nullable String companyName;
    private String companyLogoUrl;
    private @Nullable String jobTitle;
    private JobType employmentType;
    private String location;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isCurrentJob;
    private @Nullable String description;
    private List<String> technologies;
    private Integer displayOrder;
}

package com.khanh.job.dto.response.user;

import java.time.LocalDate;
import java.util.UUID;
import lombok.*;
import org.jspecify.annotations.Nullable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EducationResponse {
    private UUID id;
    private @Nullable String institutionName;
    private @Nullable String degree;
    private @Nullable String fieldOfStudy;
    private @Nullable String grade;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isCurrentlyStudying;
    private String description;
    private Integer displayOrder;
}

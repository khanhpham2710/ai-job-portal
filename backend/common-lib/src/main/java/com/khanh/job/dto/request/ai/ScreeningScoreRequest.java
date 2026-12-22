package com.khanh.job.dto.request.ai;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScreeningScoreRequest {

    private @Nullable String jobTitle;
    private @Nullable String experienceLevel;
    private @Nullable String responsibilities;

    private @Nullable String candidateSummary;
    private @Nullable List<String> candidateSkills;
    private @Nullable List<String> candidateExperience;
    private @Nullable List<String> candidateEducation;
}

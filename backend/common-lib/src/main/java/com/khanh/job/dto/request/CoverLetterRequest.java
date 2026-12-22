package com.khanh.job.dto.request;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.Data;
import org.jspecify.annotations.Nullable;

@Data
@SuppressWarnings("NullAway.Init")
public class CoverLetterRequest {

    @NotBlank(message = "Job title is required") private String jobTitle;

    private @Nullable String jobDescription;

    @NotBlank(message = "Candidate name is required") private String candidateName;

    private @Nullable String candidateSummary;
    private @Nullable List<String> candidateSkills = List.of();
    private @Nullable List<String> candidateExperience = List.of();
    private @Nullable String targetCompanyName;
}

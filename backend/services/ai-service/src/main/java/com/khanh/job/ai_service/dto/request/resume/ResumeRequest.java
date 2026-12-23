package com.khanh.job.ai_service.dto.request.resume;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.Data;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class ResumeRequest {

    @Data
    public static class ResumeSummaryRequest {

        private @Nullable String targetJobTitle;
        private @Nullable List<WorkExperienceInfo> workExperiences;
        private @Nullable List<String> skills;
        private @Nullable List<EducationInfo> educations;
        private @Nullable Integer yearOfExperience;

        @Data
        public static class WorkExperienceInfo {
            private @Nullable String jobTitle;
            private @Nullable String company;
            private @Nullable String description;
        }

        @Data
        public static class EducationInfo {
            private @Nullable String degree;
            private @Nullable String fieldOfStudy;
            private @Nullable String institutionName;
        }
    }

    @Data
    public static class ResumeImprovementRequest {

        @NotBlank(message = "Resume content is required") private @NonNull String resumeContent;

        private @Nullable String targetJobTitle;
    }

    @Data
    public static class CareerFeedbackRequest {

        @NotBlank(message = "Resume content is required") private @NonNull String resumeContent;

        // Optional — if provided, feedback is tailored toward this role
        private @Nullable String targetJobTitle;
    }
}

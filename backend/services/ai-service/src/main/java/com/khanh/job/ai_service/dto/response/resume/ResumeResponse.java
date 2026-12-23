package com.khanh.job.ai_service.dto.response.resume;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import lombok.Data;
import org.jspecify.annotations.Nullable;

public class ResumeResponse {
    @Data
    public static class ResumeImprovementResponse {

        private int overallScore;
        private @Nullable List<Improvement> improvements;
        private @Nullable List<String> strengths;
        private @Nullable String summary;

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Improvement {
            private @Nullable String section;
            private @Nullable String issue;
            private @Nullable String suggestion;
            private @Nullable String priority;
        }
    }

    @Data
    public static class CareerFeedbackResponse {

        private int profileStrength;

        private @Nullable List<String> shortlistingIssues;

        private @Nullable List<Improvement> improvements;

        private @Nullable List<JobTarget> targetJobs;

        private @Nullable String overallSummary;

        @Data
        public static class Improvement {

            private @Nullable String area; // e.g. "Skills", "Summary", "Experience"
            private @Nullable String issue; // what is weak or missing
            private @Nullable String action; // concrete step to fix it
            private @Nullable String priority;
        }

        @Data
        public static class JobTarget {
            private @Nullable String jobTitle; // e.g. "Junior Frontend Developer"
            private @Nullable String reason; // why this role fits the profile
            private @Nullable String skillMatch;
        }
    }
}

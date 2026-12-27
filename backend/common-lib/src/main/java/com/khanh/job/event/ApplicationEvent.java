package com.khanh.job.event;

import com.khanh.job.domain.enums.application.ApplicationStatus;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class ApplicationEvent {
    public static final String TOPIC = "application.status.changed";

    public static final String RETRY_TOPIC = "application.status.changed.retry";

    public static final String DLT_TOPIC = "application.status.changed.dlt";

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ApplicationStatusChangedEvent {

        private UUID applicationId;
        private UUID candidateId;
        private String candidateEmail;
        private String candidateName;
        private ApplicationStatus oldStatus;
        private ApplicationStatus newStatus;
        private String note;
        private String jobTitle;
        private String companyName;
        private LocalDateTime changedAt;
    }
}

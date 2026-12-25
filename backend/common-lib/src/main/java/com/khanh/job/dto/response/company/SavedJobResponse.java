package com.khanh.job.dto.response.company;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SavedJobResponse {
    private UUID id;
    private UUID candidateId;
    private UUID jobId;

    private JobResponse job;

    private LocalDateTime createdAt;
}

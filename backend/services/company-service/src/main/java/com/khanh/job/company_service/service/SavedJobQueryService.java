package com.khanh.job.company_service.service;

import com.khanh.job.company_service.entity.SavedJob;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SavedJobQueryService {
    List<SavedJob> getByCandidateId(UUID candidateId);

    Optional<SavedJob> getByCandidateIdAndJobId(UUID candidateId, UUID jobIb);
}

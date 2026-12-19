package com.khanh.job.application_service.service;

import com.khanh.job.application_service.entity.Application;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApplicationQueryService {
    Boolean existsByCandidateIdAndJobId(UUID candidateId, UUID jobId);

    Optional<Application> findById(UUID id);

    List<Application> findByCandidateId(UUID candidateId);

    List<Application> findByJobId(UUID jobId);
}

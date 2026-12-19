package com.khanh.job.application_service.service.impl;

import com.khanh.job.application_service.entity.Application;
import com.khanh.job.application_service.entity.specifications.ApplicationSpecifications;
import com.khanh.job.application_service.repository.ApplicationRepository;
import com.khanh.job.application_service.service.ApplicationQueryService;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class ApplicationQueryServiceImpl implements ApplicationQueryService {
    private final ApplicationRepository applicationRepository;

    @Override
    public Boolean existsByCandidateIdAndJobId(UUID candidateId, UUID jobId) {
        return applicationRepository
                .findOneActive(ApplicationSpecifications.byCandidateId(candidateId)
                        .and(ApplicationSpecifications.byJobId(jobId)))
                .isPresent();
    }

    @Override
    public Optional<Application> findById(UUID id) {
        return applicationRepository.findOneActive(id);
    }

    @Override
    public List<Application> findByCandidateId(UUID candidateId) {
        return applicationRepository.findAllActive(ApplicationSpecifications.byCandidateId(candidateId));
    }

    @Override
    public List<Application> findByJobId(UUID jobId) {
        return applicationRepository.findAllActive(ApplicationSpecifications.byJobId(jobId));
    }
}

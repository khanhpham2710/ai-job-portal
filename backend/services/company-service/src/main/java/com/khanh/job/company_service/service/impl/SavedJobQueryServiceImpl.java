package com.khanh.job.company_service.service.impl;

import com.khanh.job.company_service.entity.SavedJob;
import com.khanh.job.company_service.entity.specifications.SavedJobSpecification;
import com.khanh.job.company_service.repository.SavedJobRepository;
import com.khanh.job.company_service.service.SavedJobQueryService;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SavedJobQueryServiceImpl implements SavedJobQueryService {
    private final SavedJobRepository savedJobRepository;

    @Override
    public List<SavedJob> getByCandidateId(UUID candidateId) {
        Specification<SavedJob> spec = Specification.where(SavedJobSpecification.getByCandidateId(candidateId))
                .and(SavedJobSpecification.fetchWithJob());

        return savedJobRepository.findAllActive(spec, "job");
    }

    @Override
    public Optional<SavedJob> getByCandidateIdAndJobId(UUID candidateId, UUID jobIb) {
        Specification<SavedJob> spec = Specification.where(SavedJobSpecification.getByCandidateId(candidateId))
                .and(SavedJobSpecification.getByJobId(jobIb));

        return savedJobRepository.findOneActive(spec, "job");
    }
}

package com.khanh.job.company_service.service.impl;

import com.khanh.job.company_service.entity.JobEntity;
import com.khanh.job.company_service.entity.specifications.JobSpecification;
import com.khanh.job.company_service.repository.JobRepository;
import com.khanh.job.company_service.service.JobQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class JobQueryServiceImpl implements JobQueryService {
    private final JobRepository jobRepository;

    @Override
    public Optional<JobEntity> findById(UUID id) {
        return jobRepository.findOneActive(id);
    }

    @Override
    public List<JobEntity> findByCompanyId(UUID companyId) {
        return jobRepository.findAllActive(JobSpecification.byCompanyId(companyId));
    }
}

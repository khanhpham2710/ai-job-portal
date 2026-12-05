package com.khanh.job.company_service.service.impl;

import com.khanh.job.company_service.entity.JobCategory;
import com.khanh.job.company_service.entity.specifications.JobCategorySpecification;
import com.khanh.job.company_service.repository.JobCategoryRepository;
import com.khanh.job.company_service.service.JobCategoryQueryService;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class JobCategoryQueryServiceImpl implements JobCategoryQueryService {
    private final JobCategoryRepository jobCategoryRepository;

    @Override
    public Optional<JobCategory> getJobCategoryById(UUID id) {
        return jobCategoryRepository.findOneActive(id);
    }

    @Override
    public Optional<JobCategory> getJobCategoryByName(@NonNull String name) {
        return jobCategoryRepository.findOneActive(JobCategorySpecification.byName(name));
    }
}

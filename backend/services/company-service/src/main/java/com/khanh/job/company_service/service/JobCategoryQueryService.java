package com.khanh.job.company_service.service;

import com.khanh.job.company_service.entity.JobCategory;
import java.util.Optional;
import java.util.UUID;
import org.jspecify.annotations.NonNull;

public interface JobCategoryQueryService {
    Optional<JobCategory> getJobCategoryById(UUID id);

    Optional<JobCategory> getJobCategoryByName(@NonNull String name);
}

package com.khanh.job.company_service.service;

import com.khanh.job.common.BaseQueryModel;
import com.khanh.job.company_service.dto.response.JobSearchResponse;
import com.khanh.job.company_service.entity.JobEntity;
import com.khanh.job.dto.response.PaginationResponse;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JobQueryService {
    Optional<JobEntity> findById(UUID id);

    List<JobEntity> findByCompanyId(UUID companyId);

    PaginationResponse<JobSearchResponse> getAll(BaseQueryModel queryModel);
}

package com.khanh.job.company_service.service;

import com.khanh.job.common.BaseQueryModel;
import com.khanh.job.company_service.dto.request.JobRequest;
import com.khanh.job.company_service.dto.response.JobSearchResponse;
import com.khanh.job.dto.response.PaginationResponse;
import com.khanh.job.dto.response.company.BaseJobResponse;
import com.khanh.job.dto.response.company.JobResponse;
import java.util.List;
import java.util.UUID;

public interface JobService {
    BaseJobResponse createJob(JobRequest req);

    JobResponse getJobById(UUID id);

    PaginationResponse<JobSearchResponse> getJobs(BaseQueryModel queryModel);

    List<BaseJobResponse> getJobsByCompany(UUID companyId);

    BaseJobResponse updateJob(UUID jobId, JobRequest req);

    BaseJobResponse publishJob(UUID jobId);

    BaseJobResponse closeJob(UUID jobId);

    void deleteJob(UUID jobId);

    List<BaseJobResponse> getMyAllCompany();

    List<BaseJobResponse> getAllJobsAdmin();
}

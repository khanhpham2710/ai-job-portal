package com.khanh.job.company_service.controller;

import com.khanh.job.common.BaseController;
import com.khanh.job.common.BaseQueryModel;
import com.khanh.job.common.MessageConstant;
import com.khanh.job.common.QueryModel;
import com.khanh.job.company_service.dto.request.JobRequest;
import com.khanh.job.company_service.dto.response.JobSearchResponse;
import com.khanh.job.company_service.service.JobService;
import com.khanh.job.dto.response.ApiResponse;
import com.khanh.job.dto.response.PaginationResponse;
import com.khanh.job.dto.response.company.BaseJobResponse;
import com.khanh.job.dto.response.company.JobResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
public class JobController extends BaseController {
    private final JobService jobService;

    @PostMapping
    public ApiResponse<BaseJobResponse> createJob(@RequestBody @Valid JobRequest jobRequest) {

        return createSuccessResponse(jobService.createJob(jobRequest), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ApiResponse<JobResponse> getJobById(@PathVariable UUID id) {

        return createSuccessResponse(jobService.getJobById(id));
    }

    @GetMapping
    public ApiResponse<PaginationResponse<JobSearchResponse>> getJobs(@QueryModel BaseQueryModel queryModel) {
        return createSuccessResponse(jobService.getJobs(queryModel));
    }

    @GetMapping("/company/{companyId}")
    public ApiResponse<List<BaseJobResponse>> getJobsByCompany(@PathVariable UUID companyId) {
        return createSuccessResponse(jobService.getJobsByCompany(companyId));
    }

    @GetMapping("/my-companies")
    public ApiResponse<List<BaseJobResponse>> getMyAllCompany() {
        return createSuccessResponse(jobService.getMyAllCompany());
    }

    @PutMapping("/{id}")
    public ApiResponse<BaseJobResponse> updateJob(@PathVariable UUID id, @RequestBody @Valid JobRequest req) {
        return createSuccessResponse(jobService.updateJob(id, req));
    }

    @PatchMapping("/{id}/publish")
    public ApiResponse<BaseJobResponse> publishJob(@PathVariable UUID id) {
        return createSuccessResponse(jobService.publishJob(id));
    }

    @PatchMapping("/{id}/close")
    public ApiResponse<BaseJobResponse> closeJob(@PathVariable UUID id) {
        return createSuccessResponse(jobService.closeJob(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteJob(@PathVariable UUID id) {
        jobService.deleteJob(id);
        return createSuccessResponse(MessageConstant.JOB_DELETED_SUCCESS);
    }
}

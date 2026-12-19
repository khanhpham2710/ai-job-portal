package com.khanh.job.company_service.service.impl;

import com.khanh.job.common.BaseQueryModel;
import com.khanh.job.common.MessageConstant;
import com.khanh.job.company_service.dto.request.JobRequest;
import com.khanh.job.company_service.dto.response.JobSearchResponse;
import com.khanh.job.company_service.entity.CompanyEntity;
import com.khanh.job.company_service.entity.JobCategory;
import com.khanh.job.company_service.entity.JobEntity;
import com.khanh.job.company_service.entity.embeddable.JobLocation;
import com.khanh.job.company_service.entity.embeddable.SalaryRange;
import com.khanh.job.company_service.mapper.JobMapper;
import com.khanh.job.company_service.repository.JobRepository;
import com.khanh.job.company_service.service.*;
import com.khanh.job.domain.enums.company.JobStatus;
import com.khanh.job.dto.response.PaginationResponse;
import com.khanh.job.dto.response.company.BaseJobResponse;
import com.khanh.job.dto.response.company.JobResponse;
import com.khanh.job.exception.NotFoundException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class JobServiceImpl implements JobService {
    private final CompanyQueryService companyQueryService;
    private final JobQueryService jobQueryService;
    private final JobCategoryQueryService jobCategoryQueryService;

    private final JobRepository jobRepository;

    private final JobMapper jobMapper;

    private final CompanyService companyService;

    @Override
    public BaseJobResponse createJob(JobRequest req) {
        UUID companyId = req.getCompanyId();

        List<CompanyEntity> companies = companyQueryService.getMyCompanies();

        Optional<CompanyEntity> company = companies.stream()
                .filter(companyEntity -> companyEntity.getId().equals(companyId))
                .findFirst();

        if (company.isEmpty()) {
            throw new NotFoundException(MessageConstant.ERROR_COMPANY_NOT_FOUND);
        }

        Optional<JobCategory> category = Optional.empty();

        if (req.getCategoryId() != null) {
            category = jobCategoryQueryService.getJobCategoryById(req.getCategoryId());

            if (category.isEmpty()) {
                throw new NotFoundException(MessageConstant.ERROR_JOB_CATEGORY_NOT_FOUND);
            }
        }

        JobEntity job = JobEntity.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .requirements(req.getRequirements())
                .responsibilities(req.getResponsibilities())
                .benefits(req.getBenefits())
                .company(company.get())
                .location(buildLocation(req))
                .salaryRange(buildSalaryRange(req))
                .jobType(req.getJobType())
                .workMode(req.getWorkMode())
                .experienceLevel(req.getExperienceLevel())
                .openings(req.getOpenings())
                .applicationDeadline(req.getApplicationDeadline())
                .expiresAt(req.getExpiresAt())
                .status(JobStatus.DRAFT)
                .build();

        if (req.getPublishedAt() != null) {
            job.setPublishedAt(req.getPublishedAt().atStartOfDay());
        }
        category.ifPresent(job::setCategory);

        JobEntity savedJob = jobRepository.add(job);
        System.out.println("savedJob ================= " + savedJob);
        return jobMapper.toBaseResponse(savedJob);
    }

    @Override
    public JobResponse getJobById(UUID id) {
        JobEntity job = findJobEntityById(id);
        Hibernate.initialize(job.getCompany());
        return jobMapper.toResponse(job);
    }

    private JobEntity findJobEntityById(UUID id) {
        return jobQueryService
                .findById(id)
                .orElseThrow(() -> new NotFoundException(MessageConstant.ERROR_JOB_NOT_FOUND));
    }

    @Override
    public PaginationResponse<JobSearchResponse> getJobs(BaseQueryModel queryModel) {
        return jobQueryService.getAll(queryModel);
    }

    @Override
    public List<BaseJobResponse> getJobsByCompany(UUID companyId) {
        List<JobEntity> jobs = jobQueryService.findByCompanyId(companyId);

        return jobs.stream().map(jobMapper::toBaseResponse).collect(Collectors.toList());
    }

    @Override
    public BaseJobResponse updateJob(UUID jobId, JobRequest req) {
        JobEntity job = findJobEntityById(jobId);

        Optional<JobCategory> category = Optional.empty();

        if (req.getCategoryId() != null) {
            category = jobCategoryQueryService.getJobCategoryById(req.getCategoryId());

            if (category.isEmpty()) {
                throw new NotFoundException(MessageConstant.ERROR_JOB_CATEGORY_NOT_FOUND);
            }
        }

        job.setTitle(req.getTitle());
        job.setDescription(req.getDescription());
        job.setRequirements(req.getRequirements());
        job.setResponsibilities(req.getResponsibilities());
        job.setBenefits(req.getBenefits());
        job.setLocation(buildLocation(req));
        job.setSalaryRange(buildSalaryRange(req));
        if (category.isPresent()) job.setCategory(category.get());
        else job.setCategory(null);
        job.setJobType(req.getJobType());
        job.setWorkMode(req.getWorkMode());
        job.setExperienceLevel(req.getExperienceLevel());
        job.setOpenings(req.getOpenings());
        if (req.getPublishedAt() != null)
            job.setPublishedAt(req.getPublishedAt().atStartOfDay());
        else job.setPublishedAt(null);
        job.setApplicationDeadline(req.getApplicationDeadline());
        job.setExpiresAt(req.getExpiresAt());

        return jobMapper.toBaseResponse(job);
    }

    @Override
    public BaseJobResponse publishJob(UUID jobId) {
        JobEntity job = findJobEntityById(jobId);

        if (job.getStatus() == JobStatus.CLOSED || job.getStatus() == JobStatus.EXPIRED) {
            throw new IllegalArgumentException(MessageConstant.JOB_EXPIRED);
        }
        job.setStatus(JobStatus.OPEN);
        job.setPublishedAt(LocalDateTime.now());
        return jobMapper.toBaseResponse(job);
    }

    @Override
    public BaseJobResponse closeJob(UUID jobId) {
        JobEntity job = findJobEntityById(jobId);

        job.setStatus(JobStatus.CLOSED);
        job.setClosedAt(LocalDateTime.now());

        return jobMapper.toBaseResponse(job);
    }

    @Override
    public void deleteJob(UUID jobId) {
        JobEntity job = findJobEntityById(jobId);
        jobRepository.softDelete(job);
    }

    @Override
    public List<BaseJobResponse> getMyAllCompany() {
        return List.of();
    }

    @Override
    public List<BaseJobResponse> getAllJobsAdmin() {
        return List.of();
    }

    private SalaryRange buildSalaryRange(JobRequest req) {
        return SalaryRange.builder()
                .minSalary(req.getMinSalary())
                .maxSalary(req.getMaxSalary())
                .build();
    }

    private JobLocation buildLocation(JobRequest req) {
        return JobLocation.builder()
                .address(req.getAddress())
                .city(req.getCity())
                .state(req.getState())
                .country(req.getCountry())
                .zipCode(req.getZipCode())
                .build();
    }
}

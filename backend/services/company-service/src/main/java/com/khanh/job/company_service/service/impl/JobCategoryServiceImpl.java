package com.khanh.job.company_service.service.impl;

import com.khanh.job.common.MessageConstant;
import com.khanh.job.company_service.dto.request.JobCategoryRequest;
import com.khanh.job.company_service.entity.JobCategory;
import com.khanh.job.company_service.mapper.JobCategoryMapper;
import com.khanh.job.company_service.repository.JobCategoryRepository;
import com.khanh.job.company_service.service.JobCategoryQueryService;
import com.khanh.job.company_service.service.JobCategoryService;
import com.khanh.job.dto.response.company.JobCategoryResponse;
import com.khanh.job.exception.NotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class JobCategoryServiceImpl implements JobCategoryService {

    private final JobCategoryRepository jobCategoryRepository;
    private final JobCategoryQueryService jobCategoryQueryService;
    private final JobCategoryMapper jobCategoryMapper;

    @Override
    @Transactional
    public JobCategoryResponse createCategory(JobCategoryRequest req) {

        if (jobCategoryQueryService.getJobCategoryByName(req.getName()).isPresent()) {
            throw new IllegalArgumentException(MessageConstant.CATEGORY_NAME_EXISTS);
        }

        JobCategory parent = null;
        if (req.getParentId() != null) {
            parent = getCategoryEntityById(req.getParentId());
        }

        JobCategory category = JobCategory.builder()
                .name(req.getName())
                .description(req.getDescription())
                .iconUrl(req.getIconUrl())
                .parent(parent)
                .build();

        JobCategory saved = jobCategoryRepository.add(category);
        return jobCategoryMapper.toJobCategoryResponse(saved);
    }

    @Override
    public List<JobCategoryResponse> getAllCategories() {
        return jobCategoryRepository.findAllActive().stream()
                .map(jobCategoryMapper::toJobCategoryResponse)
                .collect(Collectors.toList());
    }

    @Override
    public JobCategoryResponse getCategoryById(UUID id) {
        JobCategory jobCategory = getCategoryEntityById(id);
        return jobCategoryMapper.toJobCategoryResponse(jobCategory);
    }

    @Override
    @Transactional
    public JobCategoryResponse updateCategory(UUID id, JobCategoryRequest req) {
        JobCategory category = getCategoryEntityById(id);

        if (!category.getName().equals(req.getName())
                && jobCategoryQueryService.getJobCategoryByName(req.getName()).isPresent()) {
            throw new IllegalArgumentException(MessageConstant.CATEGORY_NAME_EXISTS);
        }

        JobCategory parent = null;
        if (req.getParentId() != null) {
            if (req.getParentId().equals(id)) {
                throw new IllegalArgumentException("A category cannot be its own parent");
            }
            parent = getCategoryEntityById(req.getParentId());
        }

        category.setName(req.getName());
        category.setDescription(req.getDescription());
        category.setIconUrl(req.getIconUrl());
        if (parent != null) {
            category.setParent(parent);
        }

        return jobCategoryMapper.toJobCategoryResponse(category);
    }

    @Override
    @Transactional
    public void deleteCategory(UUID id) {
        JobCategory category = getCategoryEntityById(id);
        jobCategoryRepository.softDelete(category);
    }

    private JobCategory getCategoryEntityById(UUID id) {
        return jobCategoryQueryService
                .getJobCategoryById(id)
                .orElseThrow(() -> new NotFoundException(MessageConstant.ERROR_JOB_CATEGORY_NOT_FOUND));
    }
}

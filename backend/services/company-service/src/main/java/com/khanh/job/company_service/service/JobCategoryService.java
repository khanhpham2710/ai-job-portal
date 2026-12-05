package com.khanh.job.company_service.service;

import com.khanh.job.company_service.dto.request.JobCategoryRequest;
import com.khanh.job.dto.response.company.JobCategoryResponse;
import java.util.List;
import java.util.UUID;

public interface JobCategoryService {
    JobCategoryResponse createCategory(JobCategoryRequest req);

    List<JobCategoryResponse> getAllCategories();

    JobCategoryResponse getCategoryById(UUID id);

    JobCategoryResponse updateCategory(UUID id, JobCategoryRequest req);

    void deleteCategory(UUID id);
}

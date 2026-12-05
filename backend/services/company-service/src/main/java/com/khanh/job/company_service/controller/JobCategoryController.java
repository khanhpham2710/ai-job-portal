package com.khanh.job.company_service.controller;

import com.khanh.job.common.BaseController;
import com.khanh.job.common.MessageConstant;
import com.khanh.job.company_service.dto.request.JobCategoryRequest;
import com.khanh.job.company_service.service.JobCategoryService;
import com.khanh.job.dto.response.ApiResponse;
import com.khanh.job.dto.response.company.JobCategoryResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/job-categories")
public class JobCategoryController extends BaseController {

    private final JobCategoryService jobCategoryService;

    @PostMapping
    public ApiResponse<JobCategoryResponse> createCategory(@RequestBody @Valid JobCategoryRequest request) {
        return createSuccessResponse(jobCategoryService.createCategory(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ApiResponse<List<JobCategoryResponse>> getAllCategories() {
        return createSuccessResponse(jobCategoryService.getAllCategories());
    }

    @GetMapping("/{id}")
    public ApiResponse<JobCategoryResponse> getCategoryById(@PathVariable UUID id) {
        return createSuccessResponse(jobCategoryService.getCategoryById(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<JobCategoryResponse> updateCategory(
            @PathVariable UUID id, @RequestBody @Valid JobCategoryRequest req) {
        return createSuccessResponse(jobCategoryService.updateCategory(id, req));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteCategory(@PathVariable UUID id) {
        jobCategoryService.deleteCategory(id);
        return createSuccessResponse(MessageConstant.CATEGORY_DELETED_SUCCESS);
    }
}

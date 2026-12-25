package com.khanh.job.company_service.controller;

import com.khanh.job.common.BaseController;
import com.khanh.job.company_service.dto.request.SaveJobRequest;
import com.khanh.job.company_service.service.SavedJobService;
import com.khanh.job.dto.response.ApiResponse;
import com.khanh.job.dto.response.company.SavedJobResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/preferences/saved-jobs")
public class SavedJobController extends BaseController {

    private final SavedJobService savedJobService;

    @PostMapping
    public ApiResponse<SavedJobResponse> saveJob(@Valid @RequestBody SaveJobRequest req) {
        return createSuccessResponse(savedJobService.saveJob(req), HttpStatus.CREATED);
    }

    @GetMapping
    public ApiResponse<List<SavedJobResponse>> getMySavedJobs() {
        return createSuccessResponse(savedJobService.getSavedJob());
    }

    @GetMapping("/check")
    public ApiResponse<Boolean> isSaved(@RequestParam UUID jobId) {
        return createSuccessResponse(savedJobService.isSaved(jobId));
    }

    @DeleteMapping("/{savedJobId}")
    public ApiResponse<String> unsaveJob(@PathVariable UUID savedJobId) {
        savedJobService.unsaveJob(savedJobId);
        return createSuccessResponse("Job removed from saved list");
    }
}

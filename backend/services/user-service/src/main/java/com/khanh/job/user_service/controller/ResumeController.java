package com.khanh.job.user_service.controller;

import com.khanh.job.common.BaseController;
import com.khanh.job.common.MessageConstant;
import com.khanh.job.dto.response.ApiResponse;
import com.khanh.job.dto.response.user.BaseResumeResponse;
import com.khanh.job.dto.response.user.ResumeResponse;
import com.khanh.job.user_service.dto.request.CRUDResumeRequest;
import com.khanh.job.user_service.dto.request.CRUDResumeRequest.*;
import com.khanh.job.user_service.service.ResumeService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/resumes")
@RequiredArgsConstructor
public class ResumeController extends BaseController {

    private final ResumeService resumeService;

    @PostMapping
    public ApiResponse<BaseResumeResponse> createResume(@RequestBody @Valid CRUDResumeRequest req) {
        return createSuccessResponse(resumeService.createResume(req), HttpStatus.CREATED);
    }

    @PutMapping("/{resumeId}")
    public ApiResponse<BaseResumeResponse> updateResume(
            @PathVariable UUID resumeId, @RequestBody @Valid CRUDResumeRequest req) {
        return createSuccessResponse(resumeService.updateResume(resumeId, req));
    }

    @GetMapping("/{resumeId}")
    public ApiResponse<ResumeResponse> getResumeById(@PathVariable UUID resumeId) {
        return createSuccessResponse(resumeService.getResumeById(resumeId));
    }

    @GetMapping("/my")
    public ApiResponse<List<BaseResumeResponse>> getMyResumes() {
        return createSuccessResponse(resumeService.getMyResumes());
    }

    @GetMapping("/default-resume")
    public ApiResponse<ResumeResponse> getDefaultResume() {
        return createSuccessResponse(resumeService.getDefaultResume());
    }

    @PutMapping("/{resumeId}/personal-info")
    public ApiResponse<BaseResumeResponse> updatePersonalInfo(
            @PathVariable UUID resumeId, @RequestBody @Valid PersonalInfoRequest req) {
        return createSuccessResponse(resumeService.updatePersonalInfo(resumeId, req));
    }

    @PatchMapping("/{resumeId}/set-default")
    public ApiResponse<BaseResumeResponse> setDefaultResume(@PathVariable UUID resumeId) {
        return createSuccessResponse(resumeService.setDefaultResume(resumeId));
    }

    @DeleteMapping("/{resumeId}")
    public ApiResponse<String> deleteResume(@PathVariable UUID resumeId) {
        resumeService.deleteResume(resumeId);
        return createSuccessResponse(MessageConstant.RESUME_DELETED_SUCCESS);
    }
}

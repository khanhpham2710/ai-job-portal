package com.khanh.job.ai_service.controller;

import com.khanh.job.ai_service.dto.AITextResponse;
import com.khanh.job.ai_service.dto.request.resume.ResumeRequest.*;
import com.khanh.job.ai_service.dto.response.resume.ResumeResponse.*;
import com.khanh.job.ai_service.service.ResumeAiService;
import com.khanh.job.common.BaseController;
import com.khanh.job.dto.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/resume")
@RestController
@RequiredArgsConstructor
public class ResumeAiController extends BaseController {
    private final ResumeAiService resumeAiService;

    @PostMapping("/summary")
    public ApiResponse<AITextResponse> generateSummary(@RequestBody ResumeSummaryRequest resumeSummaryRequest)
            throws Exception {
        AITextResponse response = resumeAiService.generateProfessionalSummary(resumeSummaryRequest);
        return createSuccessResponse(response, HttpStatus.CREATED);
    }

    @PostMapping("/improvements")
    public ApiResponse<ResumeImprovementResponse> getImprovements(@Valid @RequestBody ResumeImprovementRequest request)
            throws Exception {
        ResumeImprovementResponse response = resumeAiService.getResumeImprovementTips(request);
        return createSuccessResponse(response);
    }

    @PostMapping("/career-feedback")
    public ApiResponse<CareerFeedbackResponse> getImprovements(@Valid @RequestBody CareerFeedbackRequest request)
            throws Exception {
        CareerFeedbackResponse response = resumeAiService.getCareerFeedback(request);
        return createSuccessResponse(response);
    }
}

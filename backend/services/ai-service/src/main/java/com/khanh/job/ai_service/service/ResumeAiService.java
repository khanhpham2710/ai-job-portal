package com.khanh.job.ai_service.service;

import com.khanh.job.ai_service.dto.AITextResponse;
import com.khanh.job.ai_service.dto.request.resume.ResumeRequest;
import com.khanh.job.ai_service.dto.response.resume.ResumeResponse;

public interface ResumeAiService {
    AITextResponse generateProfessionalSummary(ResumeRequest.ResumeSummaryRequest req) throws Exception;

    ResumeResponse.CareerFeedbackResponse getCareerFeedback(ResumeRequest.CareerFeedbackRequest req) throws Exception;

    ResumeResponse.ResumeImprovementResponse getResumeImprovementTips(ResumeRequest.ResumeImprovementRequest req)
            throws Exception;
}

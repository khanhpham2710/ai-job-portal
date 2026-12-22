package com.khanh.job.ai_service.service;

import com.khanh.job.ai_service.dto.AITextResponse;
import com.khanh.job.dto.request.CoverLetterRequest;
import com.khanh.job.dto.request.ai.ScreeningScoreRequest;
import com.khanh.job.dto.response.ai.ScreeningScoreResponse;

public interface ApplicationAiService {

    AITextResponse generateCoverLetter(CoverLetterRequest request) throws Exception;

    ScreeningScoreResponse scoreCandidate(ScreeningScoreRequest request) throws Exception;
}

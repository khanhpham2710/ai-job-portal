package com.khanh.job.ai_service.service;

import com.khanh.job.ai_service.dto.AITextResponse;
import com.khanh.job.dto.request.CoverLetterRequest;

public interface ApplicationAiService {

    AITextResponse generateCoverLetter(CoverLetterRequest request) throws Exception;
}

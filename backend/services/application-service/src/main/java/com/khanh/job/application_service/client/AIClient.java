package com.khanh.job.application_service.client;

import com.khanh.job.dto.request.ai.ScreeningScoreRequest;
import com.khanh.job.dto.response.ai.ScreeningScoreResponse;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.PostExchange;

public interface AIClient {

    @PostExchange("/application/screening-core")
    ScreeningScoreResponse scoreCandidate(@RequestBody ScreeningScoreRequest request);

    @GetExchange("/application/health")
    Object health();
}

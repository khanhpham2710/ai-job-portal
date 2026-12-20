package com.khanh.job.ai_service.controller;

import com.khanh.job.ai_service.dto.AITextResponse;
import com.khanh.job.ai_service.service.ApplicationAiService;
import com.khanh.job.common.BaseController;
import com.khanh.job.dto.request.CoverLetterRequest;
import com.khanh.job.dto.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/application")
public class ApplicationAIController extends BaseController {
    private final ApplicationAiService applicationAiService;

    @PostMapping("/cover-letter")
    public ApiResponse<AITextResponse> generateCoverLetter(@Valid @RequestBody CoverLetterRequest request)
            throws Exception {
        AITextResponse response = applicationAiService.generateCoverLetter(request);
        return createSuccessResponse(response);
    }

    @GetMapping
    public ApiResponse<String> health() {
        try {
            Thread.sleep((long) (1.5 * 60 * 1000));
        } catch (InterruptedException ex) {
            //
        }

        return createSuccessResponse("OK");
    }
}

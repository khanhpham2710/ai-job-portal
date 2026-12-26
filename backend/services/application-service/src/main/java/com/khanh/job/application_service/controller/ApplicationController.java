package com.khanh.job.application_service.controller;

import com.khanh.job.application_service.client.AIClient;
import com.khanh.job.application_service.dto.request.ApplicationRequest.*;
import com.khanh.job.application_service.service.ApplicationService;
import com.khanh.job.common.BaseController;
import com.khanh.job.dto.response.ApiResponse;
import com.khanh.job.dto.response.application.ApplicationResponse;
import com.khanh.job.dto.response.application.BaseApplicationResponse;
import com.khanh.job.exception.RemoteServiceException;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/applications")
@RequiredArgsConstructor
public class ApplicationController extends BaseController {

    private final ApplicationService applicationService;
    private final AIClient aiClient;

    @PostMapping
    public ApiResponse<BaseApplicationResponse> createApplication(
            @RequestBody @Valid CreateApplicationRequest createApplicationRequest) {
        return createSuccessResponse(
                applicationService.createApplication(createApplicationRequest), HttpStatus.CREATED);
    }

    @PostMapping("/rescore/{id}")
    public ApiResponse<String> rescore(@PathVariable UUID id) {
        return createSuccessResponse(applicationService.rescore(id));
    }

    @GetMapping("/{id}")
    public ApiResponse<ApplicationResponse> getApplicationById(@PathVariable UUID id) {
        return createSuccessResponse(applicationService.getApplicationById(id));
    }

    @GetMapping("/my")
    public ApiResponse<List<BaseApplicationResponse>> getMyApplications() {
        return createSuccessResponse(applicationService.getMyApplications());
    }

    //    can skip
    @GetMapping("/job/{jobId}")
    public ApiResponse<List<BaseApplicationResponse>> getApplicationsForJob(@PathVariable UUID jobId) {
        return createSuccessResponse(applicationService.getApplicationsForJob(jobId));
    }

    //    @GetMapping("/company")
    //    public ApiResponse<List<BaseApplicationResponse>> getApplicationsForCompany(
    //            @ModelAttribute CompanyApplicationFilterRequest filter) {
    //        return createSuccessResponse(applicationService.getApplicationsForCompany(filter));
    //    }

    @PatchMapping("/{id}/status")
    public ApiResponse<String> updateStatus(
            @PathVariable UUID id, @RequestBody @Valid UpdateApplicationStatusRequest req) {
        applicationService.updateStatus(id, req.getStatus());

        return createSuccessResponse("Update status successfully");
    }

    @PatchMapping("/{id}/withdraw")
    public ApiResponse<String> withdraw(@PathVariable UUID id, @RequestBody WithdrawApplicationRequest req) {
        applicationService.withdraw(id, req);

        return createSuccessResponse("Withdraw successfullys");
    }

    @PatchMapping("/{id}/star")
    public ApiResponse<String> toggleStar(@PathVariable UUID id) {
        applicationService.toggleStar(id);
        return createSuccessResponse("Toggle successfully");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteApplication(@PathVariable UUID id) {
        applicationService.deleteApplication(id);
        return createSuccessResponse("Application deleted successfully");
    }

    @PutMapping("/test-circuit-breaker")
    public ApiResponse<List<String>> testCircuitBreaker(
            @RequestParam(defaultValue = "20") int count, @RequestParam(defaultValue = "2000") long delayMs)
            throws InterruptedException {
        List<String> results = new ArrayList<>();

        for (int i = 1; i <= count; i++) {
            long start = System.currentTimeMillis();
            String outcome;
            try {
                aiClient.health();
                outcome = "OK";
            } catch (RemoteServiceException ex) {
                outcome = ex.getMessage() + " - " + ex.getBody();
            } catch (Exception ex) {
                outcome = ex.getClass().getSimpleName() + ": " + ex.getMessage();
            }
            System.out.printf(outcome);
            results.add("#%d (%d ms) %s".formatted(i, System.currentTimeMillis() - start, outcome));
            Thread.sleep(delayMs);
        }

        return createSuccessResponse(results);
    }
}

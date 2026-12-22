package com.khanh.job.application_service.service;

import com.khanh.job.application_service.dto.request.ApplicationRequest.*;
import com.khanh.job.domain.enums.application.ApplicationStatus;
import com.khanh.job.dto.response.application.ApplicationResponse;
import com.khanh.job.dto.response.application.BaseApplicationResponse;
import java.util.List;
import java.util.UUID;

public interface ApplicationService {
    BaseApplicationResponse createApplication(CreateApplicationRequest req);

    String rescore(UUID id);

    ApplicationResponse getApplicationById(UUID id);

    List<BaseApplicationResponse> getMyApplications();

    List<BaseApplicationResponse> getApplicationsForJob(UUID jobId);

    //    List<BaseApplicationResponse> getApplicationsForCompany(CompanyApplicationFilterRequest request);

    void updateStatus(UUID applicationId, ApplicationStatus status);

    void withdraw(UUID applicationId, WithdrawApplicationRequest req);

    void toggleStar(UUID applicationId);

    void deleteApplication(UUID applicationId);
}

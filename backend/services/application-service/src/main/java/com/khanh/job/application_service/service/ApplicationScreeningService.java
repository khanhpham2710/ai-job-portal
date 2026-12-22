package com.khanh.job.application_service.service;

import com.khanh.job.application_service.entity.Application;
import com.khanh.job.dto.response.company.JobResponse;
import com.khanh.job.dto.response.user.ResumeResponse;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface ApplicationScreeningService {

    CompletableFuture<Void> screenAsync(UUID applicationId, JobResponse job, ResumeResponse resume);

    void rescore(Application application);
}

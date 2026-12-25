package com.khanh.job.company_service.service;

import com.khanh.job.company_service.dto.request.SaveJobRequest;
import com.khanh.job.dto.response.company.SavedJobResponse;
import java.util.List;
import java.util.UUID;

public interface SavedJobService {

    SavedJobResponse saveJob(SaveJobRequest req);

    void unsaveJob(UUID savedJobId);

    List<SavedJobResponse> getSavedJob();

    boolean isSaved(UUID jobId);
}

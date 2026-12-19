package com.khanh.job.user_service.service;

import com.khanh.job.dto.response.user.BaseResumeResponse;
import com.khanh.job.dto.response.user.ResumeResponse;
import com.khanh.job.user_service.dto.request.CRUDResumeRequest;
import com.khanh.job.user_service.dto.request.CRUDResumeRequest.*;
import java.util.List;
import java.util.UUID;

public interface ResumeService {
    BaseResumeResponse createResume(CRUDResumeRequest req);

    BaseResumeResponse updateResume(UUID resumeId, CRUDResumeRequest req);

    ResumeResponse getResumeById(UUID resumeId);

    ResumeResponse getDefaultResume();

    List<BaseResumeResponse> getMyResumes();

    BaseResumeResponse updatePersonalInfo(UUID resumeId, PersonalInfoRequest req);

    BaseResumeResponse setDefaultResume(UUID resumeId);

    void deleteResume(UUID resumeId);
}

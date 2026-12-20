package com.khanh.job.application_service.client;

import com.khanh.job.dto.response.BaseResponse;
import com.khanh.job.dto.response.user.ResumeResponse;
import com.khanh.job.dto.response.user.UserResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;

public interface UserClient {

    @GetExchange("/user/{userId}")
    BaseResponse<UserResponse> getUserById(@PathVariable("userId") UUID userId);

    @GetExchange("/user/by-ids")
    BaseResponse<List<UserResponse>> getUsersByIds(@RequestParam("ids") List<UUID> ids);

    @GetExchange("/resumes/{resumeId}")
    BaseResponse<ResumeResponse> getResumeById(@PathVariable UUID resumeId);

    @GetExchange("/default-resume")
    BaseResponse<ResumeResponse> getDefaultResumeByUserId();
}

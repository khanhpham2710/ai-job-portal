package com.khanh.job.company_service.client;

import com.khanh.job.dto.response.BaseResponse;
import com.khanh.job.dto.response.user.UserResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "job-portal-user-service", url = "${services.user.url:http://localhost:5001}")
public interface UserClient {

    @GetMapping("/api/v1/user/{userId}")
    BaseResponse<UserResponse> getUserById(@PathVariable("userId") UUID userId);

    @GetMapping("/api/v1/user/by-ids")
    BaseResponse<List<UserResponse>> getUsersByIds(@RequestParam("ids") List<UUID> ids);
}

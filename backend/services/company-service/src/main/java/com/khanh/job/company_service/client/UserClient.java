package com.khanh.job.company_service.client;

import com.khanh.job.common.ServiceNames;
import com.khanh.job.dto.response.BaseResponse;
import com.khanh.job.dto.response.user.UserResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = ServiceNames.USER_SERVICE)
public interface UserClient {

    @GetMapping("/user/{userId}")
    BaseResponse<UserResponse> getUserById(@PathVariable("userId") UUID userId);

    @GetMapping("/user/by-ids")
    BaseResponse<List<UserResponse>> getUsersByIds(@RequestParam("ids") List<UUID> ids);
}

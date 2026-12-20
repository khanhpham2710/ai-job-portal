package com.khanh.job.company_service.client;

import com.khanh.job.dto.response.BaseResponse;
import com.khanh.job.dto.response.user.UserResponse;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;

public interface UserClient {

    @GetExchange("/user/{userId}")
    BaseResponse<UserResponse> getUserById(@PathVariable("userId") UUID userId);

    @GetExchange("/user/by-ids")
    BaseResponse<List<UserResponse>> getUsersByIds(@RequestParam("ids") List<UUID> ids);

    @GetExchange("/home/delay/{delay}")
    BaseResponse<Map<String, String>> getDelay(@PathVariable long delay);
}

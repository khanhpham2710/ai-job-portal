package com.khanh.job.user_service.controller;

import com.khanh.job.common.BaseController;
import com.khanh.job.dto.response.ApiResponse;
import com.khanh.job.user_service.dto.response.UserResponse;
import com.khanh.job.user_service.service.UserService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController extends BaseController {
    private final UserService userService;

    @GetMapping
    public ApiResponse<UserResponse> getUser() {
        return createSuccessResponse(userService.getUser());
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable UUID id) {
        userService.deleteUser(id);
        return createSuccessResponse(null);
    }

    @PostMapping("/restore/{id}")
    public ApiResponse<Void> restoreUser(@PathVariable UUID id) {
        userService.restoreUser(id);
        return createSuccessResponse(null);
    }
}

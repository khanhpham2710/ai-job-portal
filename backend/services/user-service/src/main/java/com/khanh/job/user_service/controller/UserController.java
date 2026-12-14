package com.khanh.job.user_service.controller;

import com.khanh.job.common.BaseController;
import com.khanh.job.dto.response.ApiResponse;
import com.khanh.job.dto.response.user.UserResponse;
import com.khanh.job.security.RequireRole;
import com.khanh.job.user_service.service.UserService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController extends BaseController {
    private final UserService userService;

    @RequireRole()
    @GetMapping
    public ApiResponse<UserResponse> getUser() {
        return createSuccessResponse(userService.getUser());
    }

    @GetMapping("/{id}")
    public ApiResponse<UserResponse> getUserById(@PathVariable UUID id) {
        return createSuccessResponse(userService.getUserById(id));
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

    @GetMapping("/by-ids")
    public ApiResponse<List<UserResponse>> getUsersByIds(@RequestParam List<UUID> ids) {
        return createSuccessResponse(userService.getUsersByIds(ids));
    }
}

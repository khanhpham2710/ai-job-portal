package com.khanh.job.user_service.service;

import com.khanh.job.dto.response.user.UserResponse;
import java.util.List;
import java.util.UUID;

public interface UserService {
    UserResponse getUser();

    UserResponse getUserById(UUID userId);

    void deleteUser(UUID userId);

    void restoreUser(UUID userId);

    List<UserResponse> getUsersByIds(List<UUID> ids);
}

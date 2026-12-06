package com.khanh.job.user_service.service.impl;

import com.khanh.job.common.MessageConstant;
import com.khanh.job.dto.response.user.UserResponse;
import com.khanh.job.exception.NotFoundException;
import com.khanh.job.user_service.entity.UserEntity;
import com.khanh.job.user_service.mapper.UserMapper;
import com.khanh.job.user_service.repository.UserRepository;
import com.khanh.job.user_service.service.UserQueryService;
import com.khanh.job.user_service.service.UserService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UserQueryService userQueryService;

    @Override
    public UserResponse getUser() {
        UserEntity userEntity = userQueryService.findCurrentUser();

        return userMapper.toResponse(userEntity);
    }

    @Override
    public UserResponse getUserById(UUID userId) {
        UserEntity userEntity = findEntityById(userId);

        return userMapper.toResponse(userEntity);
    }

    @Override
    public void deleteUser(UUID userId) {
        UserEntity userEntity = findEntityById(userId);

        userRepository.softDelete(userEntity);
    }

    @Override
    public void restoreUser(UUID userId) {
        UserEntity userEntity = findEntityById(userId);
        userRepository.restoreById(userEntity.getId());
    }

    @Override
    public List<UserResponse> getUsersByIds(List<UUID> ids) {
        List<UserEntity> userEntities = userQueryService.findByIds(ids);

        return userMapper.toResponses(userEntities);
    }

    private UserEntity findEntityById(UUID userId) {
        return userQueryService
                .findById(userId)
                .orElseThrow(() -> new NotFoundException(MessageConstant.ERROR_USER_NOT_FOUND));
    }
}

package com.khanh.job.user_service.mapper;

import com.khanh.job.config.GlobalMapperConfig;
import com.khanh.job.dto.response.user.UserResponse;
import com.khanh.job.user_service.entity.UserEntity;
import java.util.List;
import org.jspecify.annotations.NonNull;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface UserMapper {
    UserResponse toResponse(@NonNull UserEntity user);

    List<UserResponse> toResponses(@NonNull List<UserEntity> users);
}

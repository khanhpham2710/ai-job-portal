package com.khanh.job.user_service.mapper;

import com.khanh.job.config.GlobalMapperConfig;
import com.khanh.job.domain.enums.user.UserRole;
import com.khanh.job.dto.response.user.UserResponse;
import com.khanh.job.user_service.entity.Role;
import com.khanh.job.user_service.entity.UserEntity;
import java.util.List;
import java.util.Set;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class)
public interface UserMapper {
    @Mapping(target = "roles", source = "roles")
    UserResponse toResponse(@NonNull UserEntity user);

    List<UserResponse> toResponses(@NonNull List<UserEntity> users);

    default List<UserRole> mapRoles(@Nullable Set<Role> roles) {
        if (roles == null) {
            return List.of();
        }

        return roles.stream().map(Role::getName).toList();
    }
}

package com.khanh.job.application_service.mapper;

import com.khanh.job.application_service.entity.Application;
import com.khanh.job.config.GlobalMapperConfig;
import com.khanh.job.dto.response.application.ApplicationResponse;
import com.khanh.job.dto.response.application.BaseApplicationResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class)
public interface ApplicationMapper {
    @Mapping(target = "appliedAt", source = "createdAt")
    BaseApplicationResponse toBaseResponse(Application application);

    ApplicationResponse toResponse(Application application);
}

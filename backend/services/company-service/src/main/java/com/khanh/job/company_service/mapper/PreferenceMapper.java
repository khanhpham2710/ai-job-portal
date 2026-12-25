package com.khanh.job.company_service.mapper;

import com.khanh.job.company_service.entity.SavedJob;
import com.khanh.job.config.GlobalMapperConfig;
import com.khanh.job.dto.response.company.SavedJobResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class)
public interface PreferenceMapper {

    @Mapping(target = "jobId", source = "job.id")
    SavedJobResponse toResponse(SavedJob job);
}

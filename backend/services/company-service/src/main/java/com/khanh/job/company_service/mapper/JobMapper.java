package com.khanh.job.company_service.mapper;

import com.khanh.job.company_service.entity.JobEntity;
import com.khanh.job.config.GlobalMapperConfig;
import com.khanh.job.dto.response.company.BaseJobResponse;
import com.khanh.job.dto.response.company.JobResponse;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = GlobalMapperConfig.class)
public interface JobMapper {

    @Mapping(target = ".", source = "salaryRange")
    @Mapping(target = "active", expression = "java(jobEntity.isActive())")
    BaseJobResponse toBaseResponse(JobEntity jobEntity);

    @Mapping(target = ".", source = "salaryRange")
    @Mapping(target = ".", source = "location")
    @Mapping(target = "active", expression = "java(jobEntity.isActive())")
    JobResponse toResponse(JobEntity jobEntity);
}

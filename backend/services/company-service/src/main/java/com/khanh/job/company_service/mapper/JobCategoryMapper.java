package com.khanh.job.company_service.mapper;

import com.khanh.job.company_service.entity.JobCategory;
import com.khanh.job.config.GlobalMapperConfig;
import com.khanh.job.dto.response.company.JobCategoryResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class)
public interface JobCategoryMapper {
    @Mapping(target = "parentId", source = "parent.id")
    JobCategoryResponse toJobCategoryResponse(JobCategory jobCategory);
}

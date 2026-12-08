package com.khanh.job.company_service.mapper;

import com.khanh.job.company_service.entity.Employee;
import com.khanh.job.config.GlobalMapperConfig;
import com.khanh.job.dto.response.company.EmployeeResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class)
public interface EmployeeMapper {
    @Mapping(target = "companyId", source = "company.id")
    EmployeeResponse toResponse(Employee employee);
}

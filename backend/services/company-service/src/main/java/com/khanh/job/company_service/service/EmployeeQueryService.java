package com.khanh.job.company_service.service;

import com.khanh.job.company_service.entity.Employee;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface EmployeeQueryService {
    Optional<Employee> findById(UUID id);

    Set<Employee> findCurrentEmployeesByCompanyId(UUID companyId);
}

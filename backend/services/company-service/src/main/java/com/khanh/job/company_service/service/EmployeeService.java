package com.khanh.job.company_service.service;

import com.khanh.job.company_service.dto.request.CRUDEmployeesRequest;
import com.khanh.job.dto.response.company.EmployeeResponse;
import java.util.List;
import java.util.UUID;

public interface EmployeeService {
    List<EmployeeResponse> addEmployees(CRUDEmployeesRequest request, UUID companyId);

    List<EmployeeResponse> getEmployeesByCompanyId(UUID companyId);

    EmployeeResponse getEmployeeById(UUID employeeId);
}

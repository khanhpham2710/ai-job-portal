package com.khanh.job.company_service.service.impl;

import com.khanh.job.common.MessageConstant;
import com.khanh.job.company_service.client.UserClient;
import com.khanh.job.company_service.dto.request.CRUDEmployeesRequest;
import com.khanh.job.company_service.entity.CompanyEntity;
import com.khanh.job.company_service.entity.Employee;
import com.khanh.job.company_service.mapper.EmployeeMapper;
import com.khanh.job.company_service.repository.EmployeeRepository;
import com.khanh.job.company_service.service.CompanyQueryService;
import com.khanh.job.company_service.service.EmployeeQueryService;
import com.khanh.job.company_service.service.EmployeeService;
import com.khanh.job.domain.enums.user.UserStatus;
import com.khanh.job.dto.response.BaseResponse;
import com.khanh.job.dto.response.company.EmployeeResponse;
import com.khanh.job.dto.response.user.UserResponse;
import com.khanh.job.exception.NotFoundException;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeQueryService employeeQueryService;
    private final CompanyQueryService companyQueryService;
    private final EmployeeRepository employeeRepository;
    private final UserClient userClient;
    private final EmployeeMapper employeeMapper;

    @Override
    @Transactional
    public List<EmployeeResponse> addEmployees(CRUDEmployeesRequest request, UUID companyId) {
        CompanyEntity company = companyQueryService
                .getCompanyById(companyId)
                .orElseThrow(() -> new NotFoundException(MessageConstant.ERROR_COMPANY_NOT_FOUND));

        List<CRUDEmployeesRequest.EmployeeRequest> employeeRequests = request.getList();

        List<UUID> requestedIds = employeeRequests.stream()
                .map(CRUDEmployeesRequest.EmployeeRequest::getUserId)
                .toList();

        Set<UUID> uniqueIds = new HashSet<>(requestedIds);

        if (uniqueIds.size() != requestedIds.size()) {
            throw new IllegalArgumentException("Duplicate employee IDs in request");
        }

        Thread thread = Thread.currentThread();

        System.out.printf(thread.getName() + thread.getClass().getName() + thread.isVirtual());

        System.out.printf(thread.getName() + thread.getClass().getName() + thread.isVirtual());

        BaseResponse<List<UserResponse>> response = userClient.getUsersByIds(requestedIds);

        List<UserResponse> users = response.result();

        if (users == null || users.isEmpty()) {
            throw new NotFoundException(MessageConstant.ERROR_USER_NOT_FOUND);
        }

        Set<UUID> existingUserIds = users.stream().map(UserResponse::getId).collect(Collectors.toSet());

        if (!existingUserIds.containsAll(uniqueIds)) {
            Set<UUID> missingIds = uniqueIds.stream()
                    .filter(id -> !existingUserIds.contains(id))
                    .collect(Collectors.toSet());

            throw new NotFoundException(MessageConstant.ERROR_USER_NOT_FOUND + missingIds);
        }

        Set<UUID> inactiveUserIds = users.stream()
                .filter(user -> user.getStatus() == UserStatus.INACTIVE
                        || user.getStatus() == UserStatus.LOCKED
                        || user.getStatus() == UserStatus.SUSPENDED)
                .map(UserResponse::getId)
                .collect(Collectors.toSet());

        if (!inactiveUserIds.isEmpty()) {
            throw new IllegalArgumentException("Cannot add inactive users as employees: " + inactiveUserIds);
        }

        // 7. Check existing employees
        Set<UUID> currentEmployees = employeeQueryService.findCurrentEmployeesByCompanyId(companyId).stream()
                .map(Employee::getUserId)
                .collect(Collectors.toSet());

        Set<UUID> duplicatedEmployees =
                uniqueIds.stream().filter(currentEmployees::contains).collect(Collectors.toSet());

        if (!duplicatedEmployees.isEmpty()) {
            throw new IllegalArgumentException("Employees already belong to this company: " + duplicatedEmployees);
        }

        List<Employee> newEmployees = employeeRequests.stream()
                .map(e -> Employee.builder()
                        .userId(e.getUserId())
                        .company(company)
                        .employeeType(e.getEmployeeType())
                        .startDate(e.getStartDate())
                        .endDate(e.getEndDate())
                        .build())
                .toList();

        employeeRepository.addAll(newEmployees);

        return newEmployees.stream().map(employeeMapper::toResponse).toList();
    }

    @Override
    public List<EmployeeResponse> getEmployeesByCompanyId(UUID companyId) {
        CompanyEntity company = companyQueryService
                .getCompanyById(companyId)
                .orElseThrow(() -> new NotFoundException(MessageConstant.ERROR_COMPANY_NOT_FOUND));

        Set<Employee> employees = employeeQueryService.findCurrentEmployeesByCompanyId(companyId);

        List<UUID> userIds = employees.stream().map(Employee::getUserId).toList();

        List<UserResponse> responses = userClient.getUsersByIds(userIds).result();

        return employees.stream().map(employeeMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    public EmployeeResponse getEmployeeById(UUID employeeId) {
        Employee employee = employeeQueryService
                .findById(employeeId)
                .orElseThrow(() -> new NotFoundException("Employee not found with id: " + employeeId));

        return employeeMapper.toResponse(employee);
    }
}

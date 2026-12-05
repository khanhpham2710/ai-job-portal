package com.khanh.job.company_service.service.impl;

import com.khanh.job.company_service.entity.Employee;
import com.khanh.job.company_service.entity.specifications.EmployeeSpecification;
import com.khanh.job.company_service.repository.EmployeeRepository;
import com.khanh.job.company_service.service.EmployeeQueryService;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class EmployeeQueryServiceImpl implements EmployeeQueryService {
    private final EmployeeRepository employeeRepository;

    @Override
    public Optional<Employee> findById(UUID id) {
        return employeeRepository.findOneActive(id);
    }

    @Override
    public Set<Employee> findCurrentEmployeesByCompanyId(UUID companyId) {
        return new HashSet<>(employeeRepository.findAllActive(
                EmployeeSpecification.isCurrentEmployee().and(EmployeeSpecification.byCompanyId(companyId))));
    }
}

package com.khanh.job.company_service.controller;

import com.khanh.job.common.BaseController;
import com.khanh.job.company_service.dto.request.CRUDEmployeesRequest;
import com.khanh.job.company_service.service.EmployeeService;
import com.khanh.job.dto.response.ApiResponse;
import com.khanh.job.dto.response.company.EmployeeResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
public class EmployeeController extends BaseController {
    private final EmployeeService employeeService;

    @PostMapping("/{companyId}")
    public ApiResponse<String> addEmployees(
            @PathVariable UUID companyId, @RequestBody @Valid CRUDEmployeesRequest request) {
        employeeService.addEmployees(request, companyId);
        return createSuccessResponse("Successfully added employee to company", HttpStatus.CREATED);
    }

    @GetMapping("/{companyId}")
    public ApiResponse<List<EmployeeResponse>> getEmployeesByCompanyId(@PathVariable UUID companyId) {
        return createSuccessResponse(employeeService.getEmployeesByCompanyId(companyId));
    }
}

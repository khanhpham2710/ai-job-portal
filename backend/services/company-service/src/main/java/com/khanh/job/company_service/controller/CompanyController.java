package com.khanh.job.company_service.controller;

import com.khanh.job.common.BaseController;
import com.khanh.job.common.BaseQueryModel;
import com.khanh.job.common.MessageConstant;
import com.khanh.job.common.QueryModel;
import com.khanh.job.company_service.client.UserClient;
import com.khanh.job.company_service.dto.request.CRUDCompanyRequest;
import com.khanh.job.company_service.service.CompanyService;
import com.khanh.job.dto.response.ApiResponse;
import com.khanh.job.dto.response.PaginationResponse;
import com.khanh.job.dto.response.company.BaseCompanyResponse;
import com.khanh.job.dto.response.company.CompanyResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/companies")
@RequiredArgsConstructor
public class CompanyController extends BaseController {

    private final CompanyService companyService;
    private final UserClient userClient;

    @PostMapping
    public ApiResponse<BaseCompanyResponse> createCompany(@RequestBody @Valid CRUDCompanyRequest companyRequest) {
        return createSuccessResponse(companyService.createCompany(companyRequest), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ApiResponse<CompanyResponse> getCompanyById(@PathVariable UUID id) {
        return createSuccessResponse(companyService.getCompanyById(id));
    }

    @GetMapping("/my")
    public ApiResponse<List<BaseCompanyResponse>> getMyCompany() {
        return createSuccessResponse(companyService.getMyCompanies());
    }

    @GetMapping
    public ApiResponse<PaginationResponse<BaseCompanyResponse>> getAllCompanies(
            @QueryModel BaseQueryModel queryModel,
            @RequestParam(name = "version", defaultValue = "1") Integer version) {
        return createSuccessResponse(companyService.getAllCompanies(queryModel, version));
    }

    @PutMapping("/{id}")
    public ApiResponse<BaseCompanyResponse> updateCompany(
            @PathVariable UUID id, @RequestBody @Valid CRUDCompanyRequest req) {
        return createSuccessResponse(companyService.updateCompany(id, req));
    }

    @PutMapping("/pessimistic/{id}")
    public ApiResponse<BaseCompanyResponse> updateCompanyPessimistic(
            @PathVariable UUID id, @RequestBody @Valid CRUDCompanyRequest req) {
        return createSuccessResponse(companyService.updateCompanyPessimistic(id, req));
    }

    @PatchMapping("/{id}/verify")
    public ApiResponse<BaseCompanyResponse> verifyCompany(@PathVariable UUID id) {
        return createSuccessResponse(companyService.verifyCompany(id));
    }

    @PatchMapping("/{id}/deactivate")
    public ApiResponse<BaseCompanyResponse> deactivateCompany(@PathVariable UUID id) {
        return createSuccessResponse(companyService.deactivateCompany(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteCompany(@PathVariable UUID id) {
        companyService.deleteCompany(id);
        return createSuccessResponse(MessageConstant.COMPANY_DELETED_SUCCESS, HttpStatus.OK);
    }

    @GetMapping("/delay/{delay}")
    public ApiResponse<Map<String, String>> HomePagination(@PathVariable long delay) {
        return createSuccessResponse(userClient.getDelay(delay).result());
    }
}

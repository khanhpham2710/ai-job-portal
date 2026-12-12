package com.khanh.job.company_service.service;

import com.khanh.job.common.BaseQueryModel;
import com.khanh.job.company_service.dto.request.CRUDCompanyRequest;
import com.khanh.job.company_service.entity.CompanyEntity;
import com.khanh.job.dto.response.PaginationResponse;
import com.khanh.job.dto.response.company.BaseCompanyResponse;
import com.khanh.job.dto.response.company.CompanyResponse;
import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.NonNull;

public interface CompanyService {
    BaseCompanyResponse createCompany(CRUDCompanyRequest req);

    CompanyResponse getCompanyById(UUID id);

    List<BaseCompanyResponse> getMyCompanies();

    PaginationResponse<BaseCompanyResponse> getAllCompanies(BaseQueryModel queryModel, @NonNull Integer version);

    BaseCompanyResponse updateCompany(UUID companyId, CRUDCompanyRequest req);

    BaseCompanyResponse updateCompanyPessimistic(UUID companyId, CRUDCompanyRequest req);

    BaseCompanyResponse verifyCompany(UUID companyId);

    void deleteCompany(UUID companyId);

    void assertOwner(CompanyEntity company, UUID ownerId);

    void assertOwner(CompanyEntity company);

    BaseCompanyResponse deactivateCompany(UUID companyId);
}

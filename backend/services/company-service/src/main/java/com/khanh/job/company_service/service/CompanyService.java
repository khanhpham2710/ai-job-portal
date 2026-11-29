package com.khanh.job.company_service.service;

import com.khanh.job.common.BaseQueryModel;
import com.khanh.job.company_service.dto.request.CRUDCompanyRequest;
import com.khanh.job.dto.response.company.BaseCompanyResponse;
import com.khanh.job.dto.response.company.CompanyResponse;
import java.util.List;
import java.util.UUID;

public interface CompanyService {
  BaseCompanyResponse createCompany(CRUDCompanyRequest req);

  CompanyResponse getCompanyById(UUID id);

  List<BaseCompanyResponse> getMyCompanies();

  List<BaseCompanyResponse> getAllCompanies(BaseQueryModel queryModel);

  BaseCompanyResponse updateCompany(UUID companyId, CRUDCompanyRequest req);

  BaseCompanyResponse verifyCompany(UUID companyId);

  void deleteCompany(UUID companyId) throws Exception;

  BaseCompanyResponse deactivateCompany(UUID companyId);
}

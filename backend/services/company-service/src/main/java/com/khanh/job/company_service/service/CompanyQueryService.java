package com.khanh.job.company_service.service;

import com.khanh.job.common.BaseQueryModel;
import com.khanh.job.company_service.entity.CompanyEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public interface CompanyQueryService {
  Optional<CompanyEntity> getCompanyById(@NonNull UUID id);

  List<CompanyEntity> getCompaniesByOwnerId(@NonNull UUID ownerId);

  // get to check existed even deleted
  Optional<CompanyEntity> getByNameOrRegistrationNumberOrEmail(
      @Nullable String name, @Nullable String registrationNumber, @Nullable String email);

  List<CompanyEntity> getAllCompanies(BaseQueryModel queryModel);
}

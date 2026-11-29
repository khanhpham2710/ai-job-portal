package com.khanh.job.company_service.service.impl;

import com.khanh.job.common.BaseQueryModel;
import com.khanh.job.company_service.entity.CompanyEntity;
import com.khanh.job.company_service.entity.specifications.CompanySpecification;
import com.khanh.job.company_service.repository.CompanyRepository;
import com.khanh.job.company_service.service.CompanyQueryService;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CompanyQueryServiceImpl implements CompanyQueryService {

  private final CompanyRepository companyRepository;

  @Override
  public Optional<CompanyEntity> getCompanyById(@NonNull UUID id) {
    return companyRepository.findOneActive(id);
  }

  @Override
  public List<CompanyEntity> getCompaniesByOwnerId(@NonNull UUID ownerId) {
    return companyRepository.findAllActive(CompanySpecification.hasOwnerId(ownerId));
  }

  @Override
  public Optional<CompanyEntity> getByNameOrRegistrationNumberOrEmail(
      @Nullable String name, @Nullable String registrationNumber, @Nullable String email) {
    Specification<CompanyEntity> specification = null;

    if (name != null) {
      specification = CompanySpecification.hasName(name);
    }

    if (registrationNumber != null) {
      Specification<CompanyEntity> registrationSpec =
          CompanySpecification.hasRegistrationNumber(registrationNumber);

      specification = specification == null ? registrationSpec : specification.or(registrationSpec);
    }

    if (email != null) {
      Specification<CompanyEntity> emailSpec = CompanySpecification.hasEmail(email);

      specification = specification == null ? emailSpec : specification.or(emailSpec);
    }

    if (specification == null) {
      return Optional.empty();
    }

    return companyRepository.findOne(specification);
  }

  @Override
  public List<CompanyEntity> getAllCompanies(BaseQueryModel queryModel) {
    return List.of();
  }
}

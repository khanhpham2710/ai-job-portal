package com.khanh.job.company_service.service.impl;

import com.khanh.job.common.AppUserPrincipal;
import com.khanh.job.common.BaseQueryModel;
import com.khanh.job.company_service.dto.request.CRUDCompanyRequest;
import com.khanh.job.company_service.dto.request.SocialLinkRequest;
import com.khanh.job.company_service.entity.CompanyEntity;
import com.khanh.job.company_service.entity.SocialLink;
import com.khanh.job.company_service.mapper.CompanyMapper;
import com.khanh.job.company_service.repository.CompanyRepository;
import com.khanh.job.company_service.service.CompanyQueryService;
import com.khanh.job.company_service.service.CompanyService;
import com.khanh.job.domain.enums.company.CompanyStatus;
import com.khanh.job.dto.response.PaginationResponse;
import com.khanh.job.dto.response.company.BaseCompanyResponse;
import com.khanh.job.dto.response.company.CompanyResponse;
import com.khanh.job.exception.NotFoundException;
import com.khanh.job.utils.CurrentUser;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final CompanyQueryService companyQueryService;
    private final CompanyMapper companyMapper;

    @Override
    public BaseCompanyResponse createCompany(CRUDCompanyRequest req) {
        AppUserPrincipal currentUser = CurrentUser.getLoginUser();

        UUID ownerId = currentUser.userId();

        validateCompany(req);

        CompanyEntity company = CompanyEntity.builder()
                .name(req.getName())
                .tagline(req.getTagline())
                .description(req.getDescription())
                .logoUrl(req.getLogoUrl())
                .coverImageUrl(req.getCoverImageUrl())
                .website(req.getWebsite())
                .email(req.getEmail())
                .phone(req.getPhone())
                .foundedYear(req.getFoundedYear())
                .companySize(req.getCompanySize())
                .companyType(req.getCompanyType())
                .industryType(req.getIndustryType())
                .registrationNumber(req.getRegistrationNumber())
                .ownerId(ownerId)
                .socialLinks(mapSocialLinks(req.getSocialLinks()))
                .build();

        CompanyEntity saved = companyRepository.add(company);

        return companyMapper.toBaseResponse(saved);
    }

    private List<SocialLink> mapSocialLinks(List<SocialLinkRequest> socialLinks) {
        if (socialLinks == null || socialLinks.isEmpty()) {
            return new ArrayList<>();
        }

        return companyMapper.toEntities(socialLinks);
    }

    @Override
    public CompanyResponse getCompanyById(UUID id) {
        CompanyEntity company = getCompanyEntityById(id);

        // if get company list, do not forEach get social links to prevent N+1
        return companyMapper.toResponse(company, companyMapper.toResponses(company.getSocialLinks()));
    }

    @Override
    public List<BaseCompanyResponse> getMyCompanies() {
        AppUserPrincipal currentUser = CurrentUser.getLoginUser();
        List<CompanyEntity> companies = companyQueryService.getCompaniesByOwnerId(currentUser.userId());

        return companies.stream().map(companyMapper::toBaseResponse).collect(Collectors.toList());
    }

    @Override
    public PaginationResponse<BaseCompanyResponse> getAllCompanies(
            BaseQueryModel queryModel, @NonNull Integer version) {
        if (version.equals(2)) {
            return companyQueryService.getAllCompanies2(queryModel);
        }

        PaginationResponse<CompanyEntity> result = companyQueryService.getAllCompanies(queryModel);

        List<BaseCompanyResponse> companyResponses =
                result.data().stream().map(companyMapper::toBaseResponse).toList();

        return PaginationResponse.pagination(companyResponses, result.page(), result.pageSize(), result.totalCount());
    }

    @Override
    @Transactional
    public BaseCompanyResponse updateCompany(UUID companyId, CRUDCompanyRequest req) {

        CompanyEntity company = getCompanyEntityById(companyId);
        assertOwner(company);
        validateCompany(req, companyId);

        company.setName(req.getName());
        company.setTagline(req.getTagline());
        company.setDescription(req.getDescription());
        company.setLogoUrl(req.getLogoUrl());
        company.setCoverImageUrl(req.getCoverImageUrl());
        company.setWebsite(req.getWebsite());
        company.setEmail(req.getEmail());
        company.setPhone(req.getPhone());
        company.setFoundedYear(req.getFoundedYear());
        company.setCompanySize(req.getCompanySize());
        company.setCompanyType(req.getCompanyType());
        company.setIndustryType(req.getIndustryType());
        company.setRegistrationNumber(req.getRegistrationNumber());
        company.setSocialLinks(mapSocialLinks(req.getSocialLinks()));

        return companyMapper.toBaseResponse(company);
    }

    @Override
    @Transactional
    public BaseCompanyResponse verifyCompany(UUID companyId) {
        CompanyEntity company = getCompanyEntityById(companyId);

        company.setStatus(CompanyStatus.ACTIVE);
        company.setVerified(true);

        return companyMapper.toBaseResponse(company);
    }

    @Override
    @Transactional
    public void deleteCompany(UUID companyId) {
        CompanyEntity company = getCompanyEntityById(companyId);

        assertOwner(company);

        companyRepository.softDelete(company);
    }

    private void validateCompany(@NonNull CRUDCompanyRequest req, @Nullable UUID companyId)
            throws IllegalArgumentException {
        Optional<CompanyEntity> existed = companyQueryService.getByNameOrRegistrationNumberOrEmail(
                req.getName(), req.getRegistrationNumber(), req.getEmail());

        if (existed.isPresent()) {
            CompanyEntity existingCompany = existed.get();

            if (companyId != null && !existingCompany.getId().equals(companyId)) {
                if (existingCompany.getName().equals(req.getName())) {
                    throw new IllegalArgumentException("Company already exists. Please choose a different name.");
                } else if (req.getRegistrationNumber() != null
                        && existingCompany.getRegistrationNumber() != null
                        && existingCompany.getRegistrationNumber().equals(req.getRegistrationNumber())) {
                    throw new IllegalArgumentException(
                            "Company already exists. Please choose a different registration number.");
                } else if (req.getEmail() != null
                        && existingCompany.getEmail() != null
                        && req.getEmail().equals(existingCompany.getEmail())) {
                    throw new IllegalArgumentException("Email already exists. Please choose a different email.");
                }
            }
        }
    }

    private void validateCompany(@NonNull CRUDCompanyRequest req) throws IllegalArgumentException {
        validateCompany(req, null);
    }

    private void assertOwner(CompanyEntity company, UUID ownerId) throws IllegalAccessError {
        if (!company.getOwnerId().equals(ownerId)) {
            throw new IllegalAccessError("You are not the owner of this company.");
        }
    }

    private void assertOwner(CompanyEntity company) throws IllegalAccessError {
        AppUserPrincipal currentUser = CurrentUser.getLoginUser();

        assertOwner(company, currentUser.userId());
    }

    @Override
    @Transactional
    public BaseCompanyResponse deactivateCompany(UUID companyId) {
        CompanyEntity company = getCompanyEntityById(companyId);

        company.setStatus(CompanyStatus.SUSPENDED);
        company.setVerified(false);

        return companyMapper.toBaseResponse(company);
    }

    public CompanyEntity getCompanyEntityById(UUID id) throws NotFoundException {
        return companyQueryService.getCompanyById(id).orElseThrow(() -> new NotFoundException("Company not found"));
    }
}

package com.khanh.job.company_service.service.impl;

import com.khanh.job.common.AppUserPrincipal;
import com.khanh.job.common.BaseQueryModel;
import com.khanh.job.common.MessageConstant;
import com.khanh.job.company_service.dto.request.CRUDCompanyRequest;
import com.khanh.job.company_service.dto.request.SocialLinkRequest;
import com.khanh.job.company_service.entity.CompanyEntity;
import com.khanh.job.company_service.entity.Employee;
import com.khanh.job.company_service.entity.SocialLink;
import com.khanh.job.company_service.mapper.CompanyMapper;
import com.khanh.job.company_service.repository.CompanyRepository;
import com.khanh.job.company_service.service.CompanyQueryService;
import com.khanh.job.company_service.service.CompanyService;
import com.khanh.job.company_service.service.EmployeeQueryService;
import com.khanh.job.domain.enums.company.CompanyStatus;
import com.khanh.job.domain.enums.company.EmployeeRole;
import com.khanh.job.dto.response.PaginationResponse;
import com.khanh.job.dto.response.company.BaseCompanyResponse;
import com.khanh.job.dto.response.company.CompanyResponse;
import com.khanh.job.exception.NotFoundException;
import com.khanh.job.utils.CurrentUser;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final CompanyQueryService companyQueryService;
    private final CompanyMapper companyMapper;

    private final EmployeeQueryService employeeQueryService;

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

    private Set<SocialLink> mapSocialLinks(List<SocialLinkRequest> socialLinks) {
        if (socialLinks == null || socialLinks.isEmpty()) {
            return new HashSet<>();
        }

        return companyMapper.toEntities(socialLinks);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "company_detail", key = "#id", unless = "#result == null")
    public CompanyResponse getCompanyById(UUID id) {
        CompanyEntity company = getCompanyEntityById(id);

        List<SocialLink> socialLinks = company.getSocialLinks().stream().toList();

        // if get company list, do not forEach get social links to prevent N+1
        return companyMapper.toResponse(company, companyMapper.toResponses(socialLinks));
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
    @CachePut(value = "company_detail", key = "#companyId")
    public BaseCompanyResponse updateCompany(UUID companyId, CRUDCompanyRequest req) {
        CompanyEntity company = getCompanyEntityById(companyId);
        updateCompanyData(companyId, req, company);

        return companyMapper.toBaseResponse(company);
    }

    @Override
    @Transactional
    public BaseCompanyResponse updateCompanyPessimistic(UUID companyId, CRUDCompanyRequest req) {
        CompanyEntity company = companyRepository
                .findOneActiveForUpdate(companyId)
                .orElseThrow(() -> new NotFoundException(MessageConstant.ERROR_COMPANY_NOT_FOUND));
        updateCompanyData(companyId, req, company);

        try {
            Thread.sleep(10_000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        companyRepository.update(company);

        return companyMapper.toBaseResponse(company);
    }

    private void updateCompanyData(UUID companyId, CRUDCompanyRequest req, CompanyEntity company) {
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
    @CacheEvict(value = "product_detail", key = "#id")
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
                    throw new IllegalArgumentException(MessageConstant.COMPANY_NAME_EXISTS);
                } else if (req.getRegistrationNumber() != null
                        && existingCompany.getRegistrationNumber() != null
                        && existingCompany.getRegistrationNumber().equals(req.getRegistrationNumber())) {
                    throw new IllegalArgumentException(MessageConstant.COMPANY_NUMBER_EXISTS);
                } else if (req.getEmail() != null
                        && existingCompany.getEmail() != null
                        && req.getEmail().equals(existingCompany.getEmail())) {
                    throw new IllegalArgumentException(MessageConstant.EMAIL_EXISTS);
                }
            }
        }
    }

    private void validateCompany(@NonNull CRUDCompanyRequest req) throws IllegalArgumentException {
        validateCompany(req, null);
    }

    @Override
    public void assertOwner(CompanyEntity company, UUID ownerId) throws IllegalAccessError {
        boolean isOwner = company.getOwnerId().equals(ownerId);

        if (!isOwner) {
            Set<Employee> employees = company.getEmployees();

            Optional<Employee> employee =
                    employees.stream().filter(e -> e.getId().equals(ownerId)).findFirst();

            if (employee.isPresent()) {
                if (!employee.get().getEmployeeType().equals(EmployeeRole.ADMIN)) {
                    throw new IllegalAccessError(MessageConstant.NOT_COMPANY_ADMIN);
                }
            } else {
                throw new IllegalAccessError(MessageConstant.COMPANY_NOT_BELONG);
            }
        }
    }

    @Override
    public void assertOwner(CompanyEntity company) throws IllegalAccessError {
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

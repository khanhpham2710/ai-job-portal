package com.khanh.job.company_service.service.impl;

import com.khanh.job.common.AppUserPrincipal;
import com.khanh.job.common.BaseQueryModel;
import com.khanh.job.common.CommonProjection;
import com.khanh.job.company_service.entity.CompanyEntity;
import com.khanh.job.company_service.entity.QCompanyEntity;
import com.khanh.job.company_service.entity.specifications.CompanySpecification;
import com.khanh.job.company_service.repository.CompanyRepository;
import com.khanh.job.company_service.service.CompanyQueryService;
import com.khanh.job.domain.enums.company.CompanyStatus;
import com.khanh.job.dto.response.PaginationResponse;
import com.khanh.job.dto.response.company.BaseCompanyResponse;
import com.khanh.job.utils.BaseBooleanBuilder;
import com.khanh.job.utils.CurrentUser;
import com.khanh.job.utils.QueryModelUtils;
import com.querydsl.core.types.FactoryExpression;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.CaseBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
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
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public Optional<CompanyEntity> getCompanyById(@NonNull UUID id) {
        return companyRepository.findOneActive(id);
    }

    @Override
    public List<CompanyEntity> getCompaniesByOwnerId(@NonNull UUID ownerId) {
        return companyRepository.findAllActive(CompanySpecification.hasOwnerId(ownerId));
    }

    @Override
    public List<CompanyEntity> getMyCompanies() {
        AppUserPrincipal principal = CurrentUser.getLoginUser();
        return getCompaniesByOwnerId(principal.userId());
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
    public PaginationResponse<CompanyEntity> getAllCompanies(BaseQueryModel queryModel) {
        QCompanyEntity company = QCompanyEntity.companyEntity;

        JPAQuery<CompanyEntity> query = jpaQueryFactory.selectFrom(company).where(BaseBooleanBuilder.active(company));

        List<Predicate> predicates = QueryModelUtils.applyFilters(queryModel, company, company.searchText.value);
        query.where(predicates.toArray(new Predicate[0]));

        Long total = QueryModelUtils.count(query, company.id.countDistinct());

        QueryModelUtils.applySorting(query, queryModel, company);
        QueryModelUtils.applyPagination(query, queryModel);

        List<CompanyEntity> data = query.fetch();
        return QueryModelUtils.toPaginationResponse(data, queryModel, total);
    }

    @Override
    public PaginationResponse<BaseCompanyResponse> getAllCompanies2(BaseQueryModel queryModel) {
        QCompanyEntity company = QCompanyEntity.companyEntity;

        FactoryExpression<BaseCompanyResponse> expression = CommonProjection.of(
                BaseCompanyResponse.class,
                company.id,
                company.name,
                company.name.as("companyName"),
                company.status,
                company.ownerId,
                company.createdAt,
                company.updatedAt,
                new CaseBuilder()
                        .when(company.deletedAt.isNotNull())
                        .then(true)
                        .otherwise(false)
                        .as("isDeleted"),
                new CaseBuilder()
                        .when(company.status.eq(CompanyStatus.ACTIVE))
                        .then(true)
                        .otherwise(false)
                        .as("isActive"));

        JPAQuery<BaseCompanyResponse> query =
                jpaQueryFactory.select(expression).from(company).where(BaseBooleanBuilder.active(company));

        List<Predicate> predicates = QueryModelUtils.applyFilters(queryModel, expression, company.searchText.value);
        query.where(predicates.toArray(new Predicate[0]));

        Long total = QueryModelUtils.count(query, company.id.countDistinct());

        QueryModelUtils.applySorting(query, queryModel, expression);
        QueryModelUtils.applyPagination(query, queryModel);

        List<BaseCompanyResponse> data = query.fetch();
        return QueryModelUtils.toPaginationResponse(data, queryModel, total);
    }
}

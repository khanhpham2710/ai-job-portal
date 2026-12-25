package com.khanh.job.company_service.service.impl;

import com.khanh.job.common.BaseQueryModel;
import com.khanh.job.common.CommonProjection;
import com.khanh.job.company_service.dto.response.JobSearchResponse;
import com.khanh.job.company_service.entity.*;
import com.khanh.job.company_service.entity.specifications.JobSpecification;
import com.khanh.job.company_service.repository.JobRepository;
import com.khanh.job.company_service.service.JobQueryService;
import com.khanh.job.dto.response.PaginationResponse;
import com.khanh.job.utils.BaseBooleanBuilder;
import com.khanh.job.utils.QueryModelUtils;
import com.querydsl.core.types.FactoryExpression;
import com.querydsl.core.types.Predicate;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class JobQueryServiceImpl implements JobQueryService {
    private final JobRepository jobRepository;
    private final EntityManager entityManager;

    @Override
    public Optional<JobEntity> findById(UUID id) {
        return jobRepository.findOneActive(id);
    }

    @Override
    public List<JobEntity> findByCompanyId(UUID companyId) {
        return jobRepository.findAllActive(JobSpecification.byCompanyId(companyId));
    }

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public PaginationResponse<JobSearchResponse> getAll(BaseQueryModel queryModel) {
        QCompanyEntity company = QCompanyEntity.companyEntity;
        QJobEntity job = QJobEntity.jobEntity;
        QJobCategory category = QJobCategory.jobCategory;

        FactoryExpression<JobSearchResponse> expression = CommonProjection.of(
                JobSearchResponse.class,
                job.id,
                job.title,
                job.description,
                job.status,
                job.expiresAt,
                job.publishedAt,
                job.openings,
                job.benefits,
                job.requirements,
                job.salaryRange.maxSalary,
                job.salaryRange.minSalary,
                job.location.address,
                job.location.city,
                job.location.state,
                job.location.country,
                job.location.zipCode,
                job.jobType,
                job.workMode,
                job.experienceLevel,
                job.status,
                job.applicationDeadline,
                company.name.as("companyName"),
                category.name.as("categoryName"));

        JPAQuery<JobSearchResponse> query = jpaQueryFactory
                .select(expression)
                .from(job)
                .leftJoin(job.company, company)
                .leftJoin(job.category, category)
                .where(BaseBooleanBuilder.active(job))
                .where(BaseBooleanBuilder.active(company))
                .where(BaseBooleanBuilder.active(category));

        List<Predicate> predicates = QueryModelUtils.applyFilters(queryModel, expression, company.searchText.value);
        query.where(predicates.toArray(new Predicate[0]));

        Long total = QueryModelUtils.count(query, job.id.countDistinct());

        QueryModelUtils.applySorting(query, queryModel, expression);
        QueryModelUtils.applyPagination(query, queryModel);

        List<JobSearchResponse> data = query.fetch();
        return QueryModelUtils.toPaginationResponse(data, queryModel, total);
    }
}

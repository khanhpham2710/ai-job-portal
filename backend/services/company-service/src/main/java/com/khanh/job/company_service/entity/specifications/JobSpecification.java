package com.khanh.job.company_service.entity.specifications;

import com.khanh.job.company_service.entity.JobEntity;
import com.khanh.job.company_service.entity.JobEntity_;
import com.khanh.job.domain.BaseEntity_;
import com.khanh.job.domain.enums.company.JobStatus;
import java.util.UUID;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.domain.Specification;

public class JobSpecification {

    private JobSpecification() {}

    public static Specification<JobEntity> byCompanyId(@NonNull UUID companyId) {
        return (root, query, cb) -> cb.equal(root.get(JobEntity_.COMPANY).get(BaseEntity_.ID), companyId);
    }

    public static Specification<JobEntity> isDraftOrOpen() {
        return (root, query, cb) -> root.get(JobEntity_.STATUS).in(JobStatus.DRAFT, JobStatus.OPEN);
    }
}

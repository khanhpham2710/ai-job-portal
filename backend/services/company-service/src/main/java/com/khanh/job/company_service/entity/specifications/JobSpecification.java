package com.khanh.job.company_service.entity.specifications;

import com.khanh.job.company_service.entity.JobEntity;
import com.khanh.job.company_service.entity.JobEntity_;
import com.khanh.job.domain.BaseEntity_;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public class JobSpecification {

    private JobSpecification() {}

    public static Specification<JobEntity> byCompanyId(@NonNull UUID companyId) {
        return (root, query, cb) ->
                cb.equal(root.get(JobEntity_.COMPANY).get(BaseEntity_.ID), companyId);
    }
}
package com.khanh.job.company_service.entity.specifications;

import com.khanh.job.company_service.entity.JobCategory;
import com.khanh.job.company_service.entity.JobCategory_;
import lombok.NonNull;
import org.springframework.data.jpa.domain.Specification;

public class JobCategorySpecification {
    private JobCategorySpecification() {}

    public static Specification<JobCategory> byName(@NonNull String name) {
        return (root, query, cb) -> cb.equal(root.get(JobCategory_.NAME), name);
    }
    ;
}

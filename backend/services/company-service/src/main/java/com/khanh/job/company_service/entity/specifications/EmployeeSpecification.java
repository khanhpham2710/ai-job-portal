package com.khanh.job.company_service.entity.specifications;

import com.khanh.job.company_service.entity.Employee;
import com.khanh.job.company_service.entity.Employee_;
import com.khanh.job.company_service.entity.JobEntity_;
import com.khanh.job.domain.BaseEntity_;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public class EmployeeSpecification {

    private EmployeeSpecification() {}

    public static Specification<Employee> byCompanyId(UUID companyId) {
        return (root, query, cb) -> cb.equal(root.get(JobEntity_.COMPANY).get(BaseEntity_.ID), companyId);
    }

    public static Specification<Employee> isCurrentEmployee() {
        Instant now = Instant.now();

        return (root, query, cb) -> cb.and(
                cb.or(
                        cb.isNull(root.get(Employee_.START_DATE)),
                        cb.lessThanOrEqualTo(root.get(Employee_.START_DATE), now)),
                cb.or(cb.isNull(root.get(Employee_.END_DATE)), cb.greaterThan(root.get(Employee_.END_DATE), now)));
    }
}

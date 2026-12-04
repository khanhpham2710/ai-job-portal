package com.khanh.job.company_service.entity.specifications;

import com.khanh.job.company_service.entity.CompanyEntity;
import com.khanh.job.company_service.entity.CompanyEntity_;
import java.util.UUID;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.domain.Specification;

public final class CompanySpecification {

    private CompanySpecification() {}

    public static Specification<CompanyEntity> hasName(@NonNull String name) {
        return (root, query, cb) -> cb.equal(
                cb.lower(root.get(CompanyEntity_.NAME)), name.toLowerCase().trim());
    }

    public static Specification<CompanyEntity> hasEmail(@NonNull String email) {
        return (root, query, cb) -> cb.equal(
                cb.lower(root.get(CompanyEntity_.EMAIL)), email.toLowerCase().trim());
    }

    public static Specification<CompanyEntity> hasRegistrationNumber(@NonNull String registrationNumber) {
        return (root, query, cb) -> cb.equal(root.get(CompanyEntity_.REGISTRATION_NUMBER), registrationNumber);
    }

    public static Specification<CompanyEntity> hasOwnerId(@NonNull UUID ownerId) {
        return (root, query, cb) -> cb.equal(root.get(CompanyEntity_.OWNER_ID), ownerId);
    }
}

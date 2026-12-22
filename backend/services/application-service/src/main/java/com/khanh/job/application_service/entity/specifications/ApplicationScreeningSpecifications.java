package com.khanh.job.application_service.entity.specifications;

import com.khanh.job.application_service.entity.ApplicationScreening;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public class ApplicationScreeningSpecifications {
    public static Specification<ApplicationScreening> getByApplicationId(UUID applicationId) {
        return (root, query, cb) -> cb.equal(root.get("application").get("id"), applicationId);
    }
}

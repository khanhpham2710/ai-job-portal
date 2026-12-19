package com.khanh.job.application_service.entity.specifications;

import com.khanh.job.application_service.entity.Application;
import com.khanh.job.application_service.entity.Application_;
import java.util.UUID;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.domain.Specification;

public class ApplicationSpecifications {
    public static Specification<Application> byCandidateId(@NonNull UUID candidateId) {
        return (root, query, cb) -> root.get(Application_.candidateId).equalTo(candidateId);
    }

    public static Specification<Application> byJobId(@NonNull UUID jobId) {
        return (root, query, cb) -> root.get(Application_.jobId).equalTo(jobId);
    }
}

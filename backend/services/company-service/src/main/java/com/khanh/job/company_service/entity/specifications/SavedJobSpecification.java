package com.khanh.job.company_service.entity.specifications;

import com.khanh.job.company_service.entity.SavedJob;
import com.khanh.job.company_service.entity.SavedJob_;
import com.khanh.job.domain.BaseEntity_;
import jakarta.persistence.criteria.JoinType;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public class SavedJobSpecification {
    public static Specification<SavedJob> getByCandidateId(UUID candidateId) {
        return (root, query, cb) -> cb.equal(root.get(SavedJob_.CANDIDATE_ID), candidateId);
    }

    public static Specification<SavedJob> getByJobId(UUID jobId) {
        return (root, query, cb) -> cb.equal(root.get(SavedJob_.JOB).get(BaseEntity_.ID), jobId);
    }

    public static Specification<SavedJob> fetchWithJob() {
        return (root, query, cb) -> {
            root.fetch(SavedJob_.JOB, JoinType.LEFT);
            return cb.conjunction();
        };
    }
}

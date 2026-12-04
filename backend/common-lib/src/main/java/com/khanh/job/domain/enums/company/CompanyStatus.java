package com.khanh.job.domain.enums.company;

public enum CompanyStatus {
    PENDING_VERIFICATION, // just registered, awaiting admin review
    ACTIVE, // verified and operational
    SUSPENDED, // temporarily blocked by admin
    REJECTED
}

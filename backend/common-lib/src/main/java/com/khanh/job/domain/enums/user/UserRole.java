package com.khanh.job.domain.enums.user;

public enum UserRole {
    ROLE_ADMIN,
    ROLE_MODERATOR,

    ROLE_JOB_SEEKER,

    ROLE_EMPLOYER,
    ROLE_RECRUITER;

    public String authority() {
        return name();
    }

    public String role() {
        return name().replaceFirst("^ROLE_", "");
    }
}

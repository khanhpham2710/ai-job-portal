package com.khanh.job.application_service.service;

import java.util.UUID;

public interface ApplicationScreeningQueryService {
    Integer findMaxVersion(UUID applicationId);
}

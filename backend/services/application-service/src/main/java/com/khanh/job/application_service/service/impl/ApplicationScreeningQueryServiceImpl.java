package com.khanh.job.application_service.service.impl;

import com.khanh.job.application_service.entity.ApplicationScreening;
import com.khanh.job.application_service.entity.specifications.ApplicationScreeningSpecifications;
import com.khanh.job.application_service.repository.ApplicationScreeningRepository;
import com.khanh.job.application_service.service.ApplicationScreeningQueryService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ApplicationScreeningQueryServiceImpl implements ApplicationScreeningQueryService {
    private final ApplicationScreeningRepository applicationScreeningRepository;

    @Override
    public Integer findMaxVersion(UUID applicationId) {
        Sort sort = Sort.by(Sort.Direction.DESC, "screeningVersion");

        return applicationScreeningRepository
                .findBy(
                        ApplicationScreeningSpecifications.getByApplicationId(applicationId),
                        q -> q.sortBy(sort).first())
                .map(ApplicationScreening::getScreeningVersion)
                .orElse(0);
    }
}

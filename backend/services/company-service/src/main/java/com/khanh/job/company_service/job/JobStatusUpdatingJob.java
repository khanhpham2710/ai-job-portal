package com.khanh.job.company_service.job;

import com.khanh.job.company_service.entity.JobEntity;
import com.khanh.job.company_service.entity.specifications.JobSpecification;
import com.khanh.job.company_service.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.core.LockAssert;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobStatusUpdatingJob {
    private final JobRepository jobRepository;

    @Scheduled(cron = "0 0 0 * * *", zone = "UTC")
    @SchedulerLock(name = "updateJobStatuses")
    @Transactional
    public void updateJobStatuses() {
        LockAssert.assertLocked();
        List<JobEntity> jobs = jobRepository.findAllActive(JobSpecification.isDraftOrOpen());

        jobs.forEach(JobEntity::updateStatus);

        log.info("Updated status for {} jobs", jobs.size());
    }
}

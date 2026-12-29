package com.khanh.job.user_service.scheduler;

import com.khanh.job.user_service.repository.RefreshTokenRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.core.LockAssert;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
@RequiredArgsConstructor
public class TokenCleanupScheduler {

    private final RefreshTokenRepository refreshTokenRepository;

    @Scheduled(cron = "0 */1 * * * *", zone = "UTC")
    @SchedulerLock(name = "cleanExpiredTokens")
    @Transactional
    public void cleanExpiredTokens() {
        LockAssert.assertLocked();
        log.info("Running scheduled cleanup of expired/revoked refresh tokens...");
        refreshTokenRepository.deleteExpiredAndRevokedTokens(Instant.now());
        log.info("Token cleanup complete.");
    }
}

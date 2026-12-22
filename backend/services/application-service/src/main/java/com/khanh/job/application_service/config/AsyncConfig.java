package com.khanh.job.application_service.config;

import com.khanh.job.utils.AuthTokenHolder;
import java.util.concurrent.Executor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class AsyncConfig {

    @Bean("screeningExecutor")
    public Executor screeningExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("ai-screening-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setTaskDecorator(AuthTokenHolder.decorator());
        executor.setAwaitTerminationSeconds(60);
        return executor;
    }
}

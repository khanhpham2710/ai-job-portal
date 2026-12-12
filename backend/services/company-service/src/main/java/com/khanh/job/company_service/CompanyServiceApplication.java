package com.khanh.job.company_service;

import com.khanh.job.config.ApplicationConfiguration;
import com.khanh.job.config.AuditingConfiguration;
import com.khanh.job.config.OpenAPIConfig;
import com.khanh.job.config.QueryDslConfig;
import com.khanh.job.utils.BaseRepositoryImpl;
import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.khanh.job")
@Import({ApplicationConfiguration.class, AuditingConfiguration.class, QueryDslConfig.class, OpenAPIConfig.class})
@EnableJpaRepositories(repositoryBaseClass = BaseRepositoryImpl.class)
@EnableScheduling
@EnableSchedulerLock(defaultLockAtMostFor = "10m")
@EnableFeignClients
public class CompanyServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CompanyServiceApplication.class, args);
    }
}

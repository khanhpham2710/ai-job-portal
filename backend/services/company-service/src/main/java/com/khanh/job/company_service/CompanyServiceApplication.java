package com.khanh.job.company_service;

import com.khanh.job.common.ServiceNames;
import com.khanh.job.company_service.client.UserClient;
import com.khanh.job.config.*;
import com.khanh.job.utils.repository.BaseRepositoryImpl;
import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.service.registry.ImportHttpServices;

@SpringBootApplication(scanBasePackages = "com.khanh.job")
@Import({
    ApplicationConfiguration.class,
    AuditingConfiguration.class,
    QueryDslConfig.class,
    OpenAPIConfig.class,
    RedisConfig.class,
    SecurityConfig.class
})
@EnableJpaRepositories(repositoryBaseClass = BaseRepositoryImpl.class)
@EnableScheduling
@EnableSchedulerLock(defaultLockAtMostFor = "10m")
@ImportHttpServices(group = ServiceNames.USER_SERVICE, types = UserClient.class)
public class CompanyServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CompanyServiceApplication.class, args);
    }
}

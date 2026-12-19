package com.khanh.job.application_service;

import com.khanh.job.config.*;
import com.khanh.job.utils.repository.BaseRepositoryImpl;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.khanh.job")
@Import({
    ApplicationConfiguration.class,
    AuditingConfiguration.class,
    OpenAPIConfig.class,
    RedisConfig.class,
    SecurityConfig.class
})
@EnableJpaRepositories(repositoryBaseClass = BaseRepositoryImpl.class)
@EnableFeignClients
public class ApplicationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApplicationServiceApplication.class, args);
    }
}

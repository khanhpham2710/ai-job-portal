package com.khanh.job.application_service;

import com.khanh.job.application_service.client.AIClient;
import com.khanh.job.application_service.client.CompanyClient;
import com.khanh.job.application_service.client.UserClient;
import com.khanh.job.common.ServiceNames;
import com.khanh.job.config.*;
import com.khanh.job.utils.repository.BaseRepositoryImpl;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.web.service.registry.ImportHttpServices;

@SpringBootApplication(scanBasePackages = "com.khanh.job")
@Import({
    ApplicationConfiguration.class,
    AuditingConfiguration.class,
    OpenAPIConfig.class,
    RedisConfig.class,
    SecurityConfig.class
})
@EnableJpaRepositories(repositoryBaseClass = BaseRepositoryImpl.class)
@ImportHttpServices(group = ServiceNames.USER_SERVICE, types = UserClient.class)
@ImportHttpServices(group = ServiceNames.COMPANY_SERVICE, types = CompanyClient.class)
@ImportHttpServices(group = ServiceNames.AI_SERVICE, types = AIClient.class)
public class ApplicationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApplicationServiceApplication.class, args);
    }
}

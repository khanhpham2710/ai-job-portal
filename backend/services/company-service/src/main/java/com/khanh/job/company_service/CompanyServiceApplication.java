package com.khanh.job.company_service;

import com.khanh.job.config.ApplicationConfiguration;
import com.khanh.job.config.AuditingConfiguration;
import com.khanh.job.config.QueryDslConfig;
import com.khanh.job.utils.BaseRepositoryImpl;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.khanh.job")
@Import({ApplicationConfiguration.class, AuditingConfiguration.class, QueryDslConfig.class})
@EnableJpaRepositories(repositoryBaseClass = BaseRepositoryImpl.class)
public class CompanyServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CompanyServiceApplication.class, args);
    }
}

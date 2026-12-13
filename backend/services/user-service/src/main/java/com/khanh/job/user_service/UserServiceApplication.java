package com.khanh.job.user_service;

import com.khanh.job.config.ApplicationConfiguration;
import com.khanh.job.config.AuditingConfiguration;
import com.khanh.job.config.OpenAPIConfig;
import com.khanh.job.config.RedisConfig;
import com.khanh.job.utils.repository.BaseRepositoryImpl;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.khanh.job")
@Import({ApplicationConfiguration.class, AuditingConfiguration.class, OpenAPIConfig.class, RedisConfig.class})
@EnableJpaRepositories(repositoryBaseClass = BaseRepositoryImpl.class)
@EnableFeignClients
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}

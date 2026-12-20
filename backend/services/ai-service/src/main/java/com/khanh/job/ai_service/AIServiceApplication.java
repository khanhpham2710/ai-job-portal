package com.khanh.job.ai_service;

import com.khanh.job.config.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication(scanBasePackages = "com.khanh.job")
@Import({ApplicationConfiguration.class, OpenAPIConfig.class, RedisConfig.class, SecurityConfig.class})
public class AIServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AIServiceApplication.class, args);
    }
}

package com.khanh.job.ai_service.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "gemini.api")
@SuppressWarnings("NullAway.Init")
public class GeminiProperties {

    private String key;
    private String model;
    private int maxOutputTokens = 2048;
}

package com.khanh.job.notification_service.config;

import com.khanh.job.event.ApplicationEvent;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {
    private static final int PARTITIONS = 3;
    private static final int REPLICAS = 1;

    @Bean
    public NewTopic applicationStatusChangedTopic() {
        return createTopic(ApplicationEvent.TOPIC);
    }

    @Bean
    NewTopic applicationStatusChangeRetryTopic() {
        return createTopic(ApplicationEvent.RETRY_TOPIC);
    }

    @Bean
    NewTopic applicationStatusChangeDLTTopic() {
        return createTopic(ApplicationEvent.DLT_TOPIC);
    }

    private NewTopic createTopic(String name) {
        return TopicBuilder.name(name).partitions(PARTITIONS).replicas(REPLICAS).build();
    }
}

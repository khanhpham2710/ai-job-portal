package com.khanh.job.notification_service.event;

import com.khanh.job.event.ApplicationEvent;
import com.khanh.job.notification_service.service.EmailNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final EmailNotificationService emailService;

    @KafkaListener(
            topics = ApplicationEvent.TOPIC,
            groupId = "notification-service",
            containerFactory = "kafkaListenerContainerFactory")
    public void handleStatusChanged(ApplicationEvent.ApplicationStatusChangedEvent event) throws Exception {
        log.info("received   ----------- {}", event);
        emailService.sendStatusChangedEmail(event);
    }
}

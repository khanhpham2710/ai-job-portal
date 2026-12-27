package com.khanh.job.notification_service.event;

import com.khanh.job.common.ServiceNames;
import com.khanh.job.event.ApplicationEvent;
import com.khanh.job.event.ApplicationEvent.ApplicationStatusChangedEvent;
import com.khanh.job.event.KafkaErrorUtils;
import com.khanh.job.notification_service.service.EmailNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final EmailNotificationService emailService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(
            topics = ApplicationEvent.TOPIC,
            groupId = ServiceNames.NOTIFICATION_SERVICE,
            containerFactory = "kafkaListenerContainerFactory")
    public void handleStatusChanged(ApplicationStatusChangedEvent event) {

        log.info("[NOTIFICATION] received {}", event);

        emailService.sendStatusChangedEmail(event);
    }

    // Consumer retry topic
    @KafkaListener(topics = ApplicationEvent.RETRY_TOPIC, groupId = "retry-service")
    public void consumeRetry(ConsumerRecord<String, ApplicationStatusChangedEvent> record) {

        ApplicationStatusChangedEvent event = record.value();

        try {
            emailService.sendStatusChangedEmail(event);

            log.info("[RETRY-T] cứu được {}", event.getApplicationId());

        } catch (RuntimeException ex) {

            String dltTopic = ApplicationEvent.DLT_TOPIC;
            log.error("[RETRY-T] vẫn hỏng: {} → đẩy sang {}", ex.getMessage(), dltTopic);

            kafkaTemplate.send(dltTopic, record.key(), event);
        }
    }

    // Consumer DLT
    @KafkaListener(topics = ApplicationEvent.DLT_TOPIC, groupId = "dlt-monitor")
    public void consumeDlt(ConsumerRecord<String, ApplicationStatusChangedEvent> record) {

        ApplicationStatusChangedEvent event = record.value();

        // TODO: store in db
        log.error(
                """
                        [DLT] ☠ message chết: {}
                             topic gốc: {}
                             nguyên nhân: {} — {}
                        """,
                event,
                KafkaErrorUtils.header(record, KafkaHeaders.DLT_ORIGINAL_TOPIC),
                KafkaErrorUtils.header(record, KafkaHeaders.DLT_EXCEPTION_FQCN),
                KafkaErrorUtils.header(record, KafkaHeaders.DLT_EXCEPTION_MESSAGE));
    }
}

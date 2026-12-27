package com.khanh.job.notification_service.config;

import com.khanh.job.event.ApplicationEvent;
import com.khanh.job.event.KafkaErrorUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.TopicPartition;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.RetryListener;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;
import org.springframework.util.backoff.BackOff;
import org.springframework.util.backoff.FixedBackOff;

/**
 * Bộ khung xử lý lỗi cho topic payments: {@code DefaultErrorHandler} + backoff +
 * {@code RetryListener} + {@code DeadLetterPublishingRecoverer}.
 *
 * <p>Cố ý KHÔNG khai {@code DefaultErrorHandler} thành bean toàn cục: Spring Boot sẽ tự gắn
 * bean {@code CommonErrorHandler} vào mọi container, kể cả các listener {@code @RetryableTopic}
 */
@Slf4j
@Configuration
public class ErrorHandlerConfig {

    private final String retryTopic;
    private final String dltTopic;
    private final String backOffType;

    public ErrorHandlerConfig(@Value("${app.backoff:exponential}") String backOffType) {

        this.retryTopic = ApplicationEvent.RETRY_TOPIC;
        this.dltTopic = ApplicationEvent.DLT_TOPIC;
        this.backOffType = backOffType;
    }

    @Bean(name = "kafkaListenerContainerFactory")
    public ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory(
            ConsumerFactory<String, Object> consumerFactory, KafkaTemplate<String, Object> kafkaTemplate) {

        var factory = new ConcurrentKafkaListenerContainerFactory<String, Object>();

        factory.setConsumerFactory(consumerFactory);
        factory.setCommonErrorHandler(kafkaListenerErrorHandler(kafkaTemplate));

        return factory;
    }

    private DefaultErrorHandler kafkaListenerErrorHandler(KafkaTemplate<String, Object> kafkaTemplate) {

        DefaultErrorHandler errorHandler = new DefaultErrorHandler(recoverer(kafkaTemplate), backOff());

        // Lỗi dữ liệu không retry
        errorHandler.addNotRetryableExceptions(IllegalArgumentException.class);

        // Logging retry
        errorHandler.setRetryListeners(new RetryListener() {

            @Override
            public void failedDelivery(ConsumerRecord<?, ?> record, @Nullable Exception ex, int deliveryAttempt) {

                log.warn(
                        "[RETRY] attempt={} event={} error={}",
                        deliveryAttempt,
                        record.value(),
                        ex == null ? "unknown" : KafkaErrorUtils.rootCause(ex).getMessage());
            }

            @Override
            public void recovered(ConsumerRecord<?, ?> record, @Nullable Exception ex) {

                log.error("[RECOVER] Event {} exhausted retries", record.value());
            }
        });

        return errorHandler;
    }

    private DeadLetterPublishingRecoverer recoverer(KafkaTemplate<String, Object> kafkaTemplate) {

        return new DeadLetterPublishingRecoverer(kafkaTemplate, (record, exception) -> {
            String destination = KafkaErrorUtils.isRecoverable(exception) ? retryTopic : dltTopic;

            log.error(
                    "[RECOVER] {} -> {} (cause={})",
                    record.value(),
                    destination,
                    KafkaErrorUtils.rootCause(exception).getClass().getSimpleName());

            return new TopicPartition(destination, record.partition());
        });
    }

    private BackOff backOff() {

        if ("fixed".equalsIgnoreCase(backOffType)) {
            return new FixedBackOff(1000L, 2L);
        }

        var backOff = new ExponentialBackOffWithMaxRetries(2);
        backOff.setInitialInterval(1000L);
        backOff.setMultiplier(2.0);
        backOff.setMaxInterval(2000L);

        return backOff;
    }
}

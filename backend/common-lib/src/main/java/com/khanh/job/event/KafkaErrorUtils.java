package com.khanh.job.event;

import java.nio.charset.StandardCharsets;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.RecoverableDataAccessException;

public class KafkaErrorUtils {
    /**
     * Exception mà listener ném ra luôn bị bọc trong ListenerExecutionFailedException, nên
     * phải lần theo chuỗi cause thay vì so sánh trực tiếp kiểu của exception ngoài cùng.
     */
    public static boolean isRecoverable(Exception exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof RecoverableDataAccessException) {
                return true;
            }
            if (cause.getCause() == cause) {
                break;
            }
        }
        return false;
    }

    public static Throwable rootCause(@Nullable Throwable throwable) {
        if (throwable == null) return new Throwable("No exception");

        Throwable cause = throwable;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return cause;
    }

    public static String header(ConsumerRecord<String, ?> record, String name) {

        Header header = record.headers().lastHeader(name);

        return header == null ? "(không có)" : new String(header.value(), StandardCharsets.UTF_8);
    }
}

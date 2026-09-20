package com.monitorx.notificationservice.config;

import com.monitorx.events.*;
import com.monitorx.notificationservice.service.NotificationService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaRetryConfig {
    @Bean
    DefaultErrorHandler notificationErrorHandler(KafkaTemplate<String, Object> kafkaTemplate,
                                                   NotificationService notifications) {
        var recoverer = (org.springframework.kafka.listener.ConsumerRecordRecoverer) (record, exception) -> {
            notifications.markFailed(eventId(record.value()), exception);
            String key = record.key() == null ? null : record.key().toString();
            kafkaTemplate.send(record.topic() + ".DLT", key, record.value());
        };
        // Original attempt plus three retries, one second apart, then publish to <topic>.DLT.
        return new DefaultErrorHandler(recoverer, new FixedBackOff(1_000L, 3L));
    }

    private static String eventId(Object event) {
        if (event instanceof TicketCreatedEvent value) return value.getEventId();
        if (event instanceof TicketAssignedEvent value) return value.getEventId();
        if (event instanceof TicketStatusChangedEvent value) return value.getEventId();
        return null;
    }
}

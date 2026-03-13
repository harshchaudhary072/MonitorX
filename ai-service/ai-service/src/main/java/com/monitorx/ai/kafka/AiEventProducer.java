package com.monitorx.ai.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.monitorx.events.TicketAiCommentEvent;

@Component
public class AiEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public AiEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishAiComment(TicketAiCommentEvent event) {

        kafkaTemplate.send("ticket-ai-comment", event);

        System.out.println("🤖 AI suggestion published for ticket "
                + event.ticketId());
    }
}
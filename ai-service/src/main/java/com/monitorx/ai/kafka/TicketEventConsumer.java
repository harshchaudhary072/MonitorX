package com.monitorx.ai.kafka;

import com.monitorx.ai.service.AiAnalysisService;
import com.monitorx.events.TicketAiCommentEvent;
import com.monitorx.events.TicketCreatedEvent;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TicketEventConsumer {

    private final AiAnalysisService aiService;
    private final AiEventProducer producer;

    public TicketEventConsumer(AiAnalysisService aiService,
                               AiEventProducer producer) {
        this.aiService = aiService;
        this.producer = producer;
    }

    @KafkaListener(topics = "ticket-created", groupId = "ai-group")
    public void consumeTicketCreated(TicketCreatedEvent event) {

        System.out.println("🤖 AI received ticket: " + event.ticketId());

        String solution =
                aiService.generateSuggestion(
                        event.title(),
                        event.priority()
                );

        TicketAiCommentEvent aiEvent =
                new TicketAiCommentEvent(
                        event.ticketId(),
                        solution
                );

        producer.publishAiComment(aiEvent);
    }
}
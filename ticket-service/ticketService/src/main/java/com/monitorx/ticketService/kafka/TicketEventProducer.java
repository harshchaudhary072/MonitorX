package com.monitorx.ticketService.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.monitorx.events.CommentAddedEvent;
import com.monitorx.events.TicketAssignedEvent;
import com.monitorx.events.TicketCreatedEvent;
import com.monitorx.events.TicketStatusChangedEvent;

@Service
public class TicketEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public TicketEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishTicketCreated(TicketCreatedEvent event) {
        kafkaTemplate.send("ticket-created", event);
    }
    
    public void publishTicketAssigned(TicketAssignedEvent event) {
        kafkaTemplate.send("ticket-assigned", event);
    }

    public void publishTicketStatusChanged(TicketStatusChangedEvent event) {
        kafkaTemplate.send("ticket-status-changed", event);
    }

    public void publishCommentAdded(CommentAddedEvent event) {
        kafkaTemplate.send("ticket-comment-added", event);
    }
}
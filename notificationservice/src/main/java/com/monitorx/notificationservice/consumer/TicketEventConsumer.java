package com.monitorx.notificationservice.consumer;

import com.monitorx.events.*;
import com.monitorx.notificationservice.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TicketEventConsumer {

    private final NotificationService notificationService;

    public TicketEventConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "ticket-created", groupId = "notification-group")
    public void consumeTicketCreated(TicketCreatedEvent event) {
        notificationService.handleTicketCreated(event);
    }

    @KafkaListener(topics = "ticket-assigned", groupId = "notification-group")
    public void consumeTicketAssigned(TicketAssignedEvent event) {
        notificationService.handleTicketAssigned(event);
    }

    @KafkaListener(topics = "ticket-status-changed", groupId = "notification-group")
    public void consumeStatusChanged(TicketStatusChangedEvent event) {
        notificationService.handleStatusChanged(event);
    }

    @KafkaListener(topics = "ticket-comment-added", groupId = "notification-group")
    public void consumeCommentAdded(CommentAddedEvent event) {
        notificationService.handleCommentAdded(event);
    }
}
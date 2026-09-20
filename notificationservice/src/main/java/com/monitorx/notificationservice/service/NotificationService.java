package com.monitorx.notificationservice.service;

import com.monitorx.events.*;
import com.monitorx.notificationservice.client.RecipientClient;
import com.monitorx.notificationservice.entity.*;
import com.monitorx.notificationservice.repository.EmailDeliveryRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.function.Supplier;

@Service
public class NotificationService {
    private final RecipientClient recipients;
    private final EmailTemplateService templates;
    private final EmailSender sender;
    private final EmailDeliveryRepository deliveries;

    public NotificationService(RecipientClient recipients, EmailTemplateService templates,
            EmailSender sender, EmailDeliveryRepository deliveries) {
        this.recipients = recipients;
        this.templates = templates;
        this.sender = sender;
        this.deliveries = deliveries;
    }

    public void handleTicketCreated(TicketCreatedEvent event) {
        deliver(event.getEventId(), NotificationType.TICKET_CREATED, event.getTicketId(), event.getCreatedBy(),
                () -> templates.ticketCreated(event));
    }

    public void handleTicketAssigned(TicketAssignedEvent event) {
        deliver(event.getEventId(), NotificationType.TICKET_ASSIGNED, event.getTicketId(), event.getAssignedTo(),
                () -> templates.ticketAssigned(event));
    }

    public void handleStatusChanged(TicketStatusChangedEvent event) {
        deliver(event.getEventId(), NotificationType.TICKET_STATUS_CHANGED, event.getTicketId(), event.getCreatedBy(),
                () -> templates.statusChanged(event));
    }

    public void handleCommentAdded(CommentAddedEvent event) {
        // Comment email is intentionally outside the first notification release.
    }

    private void deliver(String eventId, NotificationType type, Long ticketId, Long recipientUserId,
                         Supplier<EmailContent> contentSupplier) {
        if (eventId == null || eventId.isBlank()) {
            throw new IllegalArgumentException("Notification event has no event ID");
        }
        EmailDelivery delivery = deliveries.findByEventId(eventId)
                .orElseGet(() -> newDelivery(eventId, type, ticketId, recipientUserId));
        if (delivery.getStatus() == DeliveryStatus.SENT || delivery.getStatus() == DeliveryStatus.SKIPPED) return;

        delivery.setAttemptCount(delivery.getAttemptCount() + 1);
        delivery.setUpdatedAt(LocalDateTime.now());
        deliveries.saveAndFlush(delivery);
        try {
            var recipient = recipients.find(recipientUserId);
            delivery.setRecipientEmail(recipient.email());
            if (!recipient.enabled()) {
                delivery.setStatus(DeliveryStatus.SKIPPED);
                delivery.setLastError("Recipient account is disabled");
                delivery.setUpdatedAt(LocalDateTime.now());
                deliveries.save(delivery);
                return;
            }
            EmailContent content = contentSupplier.get();
            delivery.setSubject(content.subject());
            sender.send(recipient.email(), content);
            delivery.setStatus(DeliveryStatus.SENT);
            delivery.setSentAt(LocalDateTime.now());
            delivery.setLastError(null);
            delivery.setUpdatedAt(LocalDateTime.now());
            deliveries.save(delivery);
        } catch (RuntimeException ex) {
            delivery.setStatus(DeliveryStatus.RETRYING);
            delivery.setLastError(shortMessage(ex));
            delivery.setUpdatedAt(LocalDateTime.now());
            deliveries.save(delivery);
            throw ex;
        }
    }

    public void markFailed(String eventId, Exception exception) {
        if (eventId == null) return;
        deliveries.findByEventId(eventId).ifPresent(delivery -> {
            delivery.setStatus(DeliveryStatus.FAILED);
            delivery.setLastError(shortMessage(exception));
            delivery.setUpdatedAt(LocalDateTime.now());
            deliveries.save(delivery);
        });
    }

    private static EmailDelivery newDelivery(String eventId, NotificationType type, Long ticketId,
                                               Long recipientUserId) {
        if (ticketId == null || recipientUserId == null) {
            throw new IllegalArgumentException("Notification event is missing ticket or recipient data");
        }
        EmailDelivery delivery = new EmailDelivery();
        LocalDateTime now = LocalDateTime.now();
        delivery.setEventId(eventId);
        delivery.setType(type);
        delivery.setTicketId(ticketId);
        delivery.setRecipientUserId(recipientUserId);
        delivery.setStatus(DeliveryStatus.PENDING);
        delivery.setCreatedAt(now);
        delivery.setUpdatedAt(now);
        return delivery;
    }

    private static String shortMessage(Throwable throwable) {
        String message = throwable.getMessage();
        if (message == null || message.isBlank()) message = throwable.getClass().getSimpleName();
        return message.length() > 1900 ? message.substring(0, 1900) : message;
    }
}

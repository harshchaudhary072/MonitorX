package com.monitorx.notificationservice.service;

import com.monitorx.events.*;
import com.monitorx.notificationservice.client.*;
import com.monitorx.notificationservice.entity.*;
import com.monitorx.notificationservice.repository.EmailDeliveryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class NotificationServiceTests {
    private RecipientClient recipients;
    private EmailTemplateService templates;
    private EmailSender sender;
    private EmailDeliveryRepository deliveries;
    private NotificationService service;

    @BeforeEach
    void setUp() {
        recipients = mock(RecipientClient.class);
        templates = mock(EmailTemplateService.class);
        sender = mock(EmailSender.class);
        deliveries = mock(EmailDeliveryRepository.class);
        service = new NotificationService(recipients, templates, sender, deliveries);
        when(deliveries.findByEventId(anyString())).thenReturn(Optional.empty());
        when(deliveries.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));
        when(deliveries.save(any())).thenAnswer(call -> call.getArgument(0));
        when(recipients.find(anyLong())).thenAnswer(call ->
                new UserContact(call.getArgument(0), "recipient@example.test", true));
        when(templates.ticketCreated(any())).thenReturn(content("created"));
        when(templates.ticketAssigned(any())).thenReturn(content("assigned"));
        when(templates.statusChanged(any())).thenReturn(content("status"));
    }

    @Test
    void sendsCreationEmailToCreatorAndRecordsDelivery() {
        var event = createdEvent();
        service.handleTicketCreated(event);

        verify(recipients).find(10L);
        verify(sender).send("recipient@example.test", content("created"));
        verify(deliveries).save(argThat(delivery -> delivery.getType() == NotificationType.TICKET_CREATED
                && delivery.getStatus() == DeliveryStatus.SENT && delivery.getAttemptCount() == 1
                && delivery.getSentAt() != null));
    }

    @Test
    void sendsAssignmentEmailToAssignee() {
        var event = new TicketAssignedEvent(2L, 20L, "Printer offline");
        service.handleTicketAssigned(event);
        verify(recipients).find(20L);
        verify(sender).send("recipient@example.test", content("assigned"));
    }

    @Test
    void sendsStatusEmailToCreator() {
        var event = new TicketStatusChangedEvent(2L, "OPEN", "IN_PROGRESS");
        event.setCreatedBy(10L);
        event.setTitle("Printer offline");
        service.handleStatusChanged(event);
        verify(recipients).find(10L);
        verify(sender).send("recipient@example.test", content("status"));
    }

    @Test
    void successfulDuplicateEventDoesNotSendAgain() {
        EmailDelivery sent = delivery(DeliveryStatus.SENT);
        when(deliveries.findByEventId("event-1")).thenReturn(Optional.of(sent));
        service.handleTicketCreated(createdEvent());
        verifyNoInteractions(recipients, templates, sender);
    }

    @Test
    void disabledRecipientIsRecordedAsSkipped() {
        when(recipients.find(10L)).thenReturn(new UserContact(10L, "disabled@example.test", false));
        service.handleTicketCreated(createdEvent());
        verifyNoInteractions(sender);
        verify(deliveries).save(argThat(delivery -> delivery.getStatus() == DeliveryStatus.SKIPPED));
    }

    @Test
    void mailFailureIsRecordedAndRethrownForKafkaRetry() {
        doThrow(new IllegalStateException("SMTP unavailable")).when(sender)
                .send("recipient@example.test", content("created"));
        assertThatThrownBy(() -> service.handleTicketCreated(createdEvent()))
                .isInstanceOf(IllegalStateException.class).hasMessage("SMTP unavailable");
        verify(deliveries).save(argThat(delivery -> delivery.getStatus() == DeliveryStatus.RETRYING
                && delivery.getLastError().contains("SMTP unavailable")));
    }

    @Test
    void exhaustedRetriesCanBeMarkedFailed() {
        EmailDelivery retrying = delivery(DeliveryStatus.RETRYING);
        when(deliveries.findByEventId("event-1")).thenReturn(Optional.of(retrying));
        service.markFailed("event-1", new RuntimeException("still down"));
        verify(deliveries).save(argThat(delivery -> delivery.getStatus() == DeliveryStatus.FAILED
                && delivery.getLastError().equals("still down")));
    }

    private static TicketCreatedEvent createdEvent() {
        var event = new TicketCreatedEvent(2L, "Printer offline", "HIGH", "OPEN");
        event.setEventId("event-1");
        event.setCreatedBy(10L);
        return event;
    }

    private static EmailContent content(String value) {
        return new EmailContent(value, value + " plain", value + " html");
    }

    private static EmailDelivery delivery(DeliveryStatus status) {
        EmailDelivery value = new EmailDelivery();
        value.setEventId("event-1");
        value.setType(NotificationType.TICKET_CREATED);
        value.setTicketId(2L);
        value.setRecipientUserId(10L);
        value.setStatus(status);
        value.setAttemptCount(1);
        value.setCreatedAt(java.time.LocalDateTime.now());
        value.setUpdatedAt(java.time.LocalDateTime.now());
        return value;
    }
}

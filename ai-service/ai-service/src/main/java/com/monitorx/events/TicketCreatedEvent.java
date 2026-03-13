package com.monitorx.events;

public record TicketCreatedEvent(
        Long ticketId,
        String title,
        String priority,
        String status
) {}
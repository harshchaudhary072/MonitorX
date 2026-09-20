package com.monitorx.events;

@com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
public record TicketCreatedEvent(
        Long ticketId,
        String title,
        String priority,
        String status
) {}
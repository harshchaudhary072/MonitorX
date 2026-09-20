package com.monitorx.events;

public record TicketAiCommentEvent(
	        Long ticketId,
	        String message
) {}

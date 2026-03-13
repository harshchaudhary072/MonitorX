package com.monitorx.ticketService.dto;

import com.monitorx.ticketService.entity.TicketStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(
        @NotNull TicketStatus status
) {}
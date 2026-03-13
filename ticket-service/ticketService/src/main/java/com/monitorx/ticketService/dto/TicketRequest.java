package com.monitorx.ticketService.dto;

import com.monitorx.ticketService.entity.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TicketRequest(
        @NotBlank String title,
        @NotBlank String description,
        @NotNull Priority priority
) {}
package com.monitorx.ticketService.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateDescriptionRequest(
        @NotBlank String description
) {}
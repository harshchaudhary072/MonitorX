package com.monitorx.ticketService.dto;

import jakarta.validation.constraints.NotBlank;

public record CommentRequest(
        @NotBlank String message
) {}
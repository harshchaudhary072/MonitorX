package com.monitorx.ticketService.security;

import java.util.Set;

public record TicketPrincipal(Long userId, String email, Set<String> roles) {
    public TicketPrincipal {
        roles = Set.copyOf(roles);
    }

    public String rolesHeader() {
        return String.join(",", roles);
    }
}

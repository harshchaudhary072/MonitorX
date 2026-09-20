package com.monitorx.ticketService.service;

import com.monitorx.ticketService.entity.Ticket;
import com.monitorx.ticketService.exception.TicketNotFoundException;
import com.monitorx.ticketService.repository.TicketRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class TicketLookupService {

    private final TicketRepository ticketRepository;

    public TicketLookupService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    // Cache only the lookup; callers must authorize access on every request.
    @Cacheable(value = "tickets", key = "#id")
    public Ticket getById(Long id) {
        return ticketRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
    }
}

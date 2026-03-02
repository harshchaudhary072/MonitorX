package com.monitorx.ticketService.controller;



import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.monitorx.ticketService.dto.TicketRequest;
import com.monitorx.ticketService.dto.TicketResponse;
import com.monitorx.ticketService.entity.Priority;
import com.monitorx.ticketService.entity.TicketStatus;
import com.monitorx.ticketService.service.TicketService;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping("/create")
    public TicketResponse createTicket(@RequestBody TicketRequest request,
                                       Authentication authentication) {
        return ticketService.createTicket(request, authentication);
    }

    @GetMapping("/{id}")
    public TicketResponse getTicket(@PathVariable Long id) {
        return ticketService.getTicketById(id);
    }

    @GetMapping
    public List<TicketResponse> getAllTickets(
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) Priority priority) {

        return ticketService.filterTickets(status, priority);
    }
}
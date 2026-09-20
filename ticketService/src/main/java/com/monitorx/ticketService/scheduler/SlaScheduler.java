package com.monitorx.ticketService.scheduler;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.monitorx.ticketService.entity.Ticket;
import com.monitorx.ticketService.entity.TicketStatus;
import com.monitorx.ticketService.repository.TicketRepository;

@Component
public class SlaScheduler {

    private final TicketRepository ticketRepository;

    public SlaScheduler(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Scheduled(fixedRate = 60000) // every 1 minute
    public void checkOverdueTickets() {

        List<Ticket> openTickets =
                ticketRepository.findByStatusAndDeletedFalse(TicketStatus.OPEN);

        for (Ticket ticket : openTickets) {

            if (!ticket.isOverdue() &&
                ticket.getDueDate() != null &&
                ticket.getDueDate().isBefore(LocalDateTime.now())) {

                ticket.setOverdue(true);
                ticketRepository.save(ticket);
            }
        }
    }
}
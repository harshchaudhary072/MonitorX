package com.monitorx.ticketService.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.monitorx.ticketService.entity.Priority;
import com.monitorx.ticketService.entity.Ticket;
import com.monitorx.ticketService.entity.TicketStatus;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByStatus(TicketStatus status);

    List<Ticket> findByPriority(Priority priority);

    List<Ticket> findByStatusAndPriority(TicketStatus status, Priority priority);
}
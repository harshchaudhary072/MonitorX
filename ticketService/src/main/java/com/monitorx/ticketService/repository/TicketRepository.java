package com.monitorx.ticketService.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.monitorx.ticketService.entity.Ticket;
import com.monitorx.ticketService.entity.TicketStatus;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Page<Ticket> findByStatusAndDeletedFalse(TicketStatus status, Pageable pageable);

    Page<Ticket> findByCreatedByAndDeletedFalse(Long createdBy, Pageable pageable);

    Page<Ticket> findByCreatedByAndStatusAndDeletedFalse(Long createdBy, TicketStatus status, Pageable pageable);
    
    Optional<Ticket> findByIdAndDeletedFalse(Long id);
    
    Page<Ticket> findByDeletedFalse(Pageable pageable);
    
    List<Ticket> findByStatusAndDeletedFalse(TicketStatus status);
}

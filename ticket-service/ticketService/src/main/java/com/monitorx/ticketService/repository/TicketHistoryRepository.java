package com.monitorx.ticketService.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.monitorx.ticketService.entity.TicketHistory;

public interface TicketHistoryRepository 
extends JpaRepository<TicketHistory, Long> {

List<TicketHistory> findByTicketIdOrderByTimestampDesc(Long ticketId);
}
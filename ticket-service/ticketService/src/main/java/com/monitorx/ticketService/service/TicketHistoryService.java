package com.monitorx.ticketService.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.monitorx.ticketService.entity.HistoryAction;
import com.monitorx.ticketService.entity.TicketHistory;
import com.monitorx.ticketService.repository.TicketHistoryRepository;

@Service
public class TicketHistoryService {

    private final TicketHistoryRepository repository;

    public TicketHistoryService(TicketHistoryRepository repository) {
        this.repository = repository;
    }
    
    public List<TicketHistory> getByTicketId(Long ticketId) {
        return repository.findByTicketIdOrderByTimestampDesc(ticketId);
    }

    public void log(Long ticketId,
                    HistoryAction action,
                    String oldValue,
                    String newValue,
                    Long userId) {

        TicketHistory history = new TicketHistory();
        history.setTicketId(ticketId);
        history.setAction(action);
        history.setOldValue(oldValue);
        history.setNewValue(newValue);
        history.setPerformedBy(userId);
        history.setTimestamp(LocalDateTime.now());

        repository.save(history);
    }
}
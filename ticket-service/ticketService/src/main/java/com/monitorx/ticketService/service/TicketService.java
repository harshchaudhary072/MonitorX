package com.monitorx.ticketService.service;

import com.monitorx.events.CommentAddedEvent;
import com.monitorx.events.TicketAssignedEvent;
import com.monitorx.events.TicketCreatedEvent;
import com.monitorx.events.TicketStatusChangedEvent;
import com.monitorx.ticketService.dto.*;
import com.monitorx.ticketService.entity.*;
import com.monitorx.ticketService.entity.HistoryAction;
import com.monitorx.ticketService.exception.*;
import com.monitorx.ticketService.kafka.TicketEventProducer;
import com.monitorx.ticketService.repository.*;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final CommentRepository commentRepository;
    private final TicketHistoryService historyService;
    private final TicketEventProducer ticketEventProducer;

    public TicketService(TicketRepository ticketRepository,
                         CommentRepository commentRepository,
                         TicketHistoryService historyService,
                         TicketEventProducer producer) {
        this.ticketRepository = ticketRepository;
        this.commentRepository = commentRepository;
        this.historyService = historyService;       
        this.ticketEventProducer = producer;
    }

    // ================= CREATE =================

    public Ticket create(TicketRequest request, Long userId) {

        Ticket ticket = new Ticket();
        ticket.setTitle(request.title());
        ticket.setDescription(request.description());
        ticket.setPriority(request.priority());
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setCreatedBy(userId);
        ticket.setCreatedAt(LocalDateTime.now());
        ticket.setUpdatedAt(LocalDateTime.now());
        ticket.setDeleted(false);
        ticket.setDueDate(calculateDueDate(request.priority()));
        ticket.setOverdue(false);

        Ticket saved = ticketRepository.save(ticket);

        // Log history
        historyService.log(
                saved.getId(),
                HistoryAction.CREATED,
                null,
                TicketStatus.OPEN.name(),
                userId
        );
        
        TicketCreatedEvent event = new TicketCreatedEvent(
                saved.getId(),
                saved.getTitle(),
                saved.getPriority().name(),
                saved.getStatus().name()
        );

        ticketEventProducer.publishTicketCreated(event);

        return saved;
    }

    // ================= GET =================

    public Ticket getById(Long id, Long userId, String roles) {

        Ticket ticket = ticketRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new TicketNotFoundException(id));

        if (roles.contains("USER") && !ticket.getCreatedBy().equals(userId)) {
            throw new UnauthorizedActionException("You can view only your tickets");
        }

        return ticket;
    }

    // ================= UPDATE DESCRIPTION =================

    public Ticket updateDescription(Long id,
                                    UpdateDescriptionRequest request,
                                    Long userId) {

        Ticket ticket = ticketRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new TicketNotFoundException(id));

        if (!ticket.getCreatedBy().equals(userId))
            throw new UnauthorizedActionException("Only creator can update");

        if (ticket.getStatus() == TicketStatus.CLOSED)
            throw new UnauthorizedActionException("Cannot update closed ticket");

        String oldDescription = ticket.getDescription();

        ticket.setDescription(request.description());
        ticket.setUpdatedAt(LocalDateTime.now());

        Ticket updated = ticketRepository.save(ticket);

        historyService.log(
                id,
                HistoryAction.STATUS_CHANGED,
                oldDescription,
                request.description(),
                userId
        );

        return updated;
    }

    // ================= ASSIGN =================

    public Ticket assign(Long id, Long assignTo, String roles, Long userId) {

        Ticket ticket = ticketRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new TicketNotFoundException(id));

        if (!roles.contains("SUPPORT") && !roles.contains("ADMIN"))
            throw new UnauthorizedActionException("Only support/admin can assign");

        if (ticket.getStatus() != TicketStatus.OPEN)
            throw new UnauthorizedActionException("Only OPEN tickets can be assigned");

        String oldValue = ticket.getAssignedTo() == null ? null : ticket.getAssignedTo().toString();

        ticket.setAssignedTo(assignTo);
        ticket.setUpdatedAt(LocalDateTime.now());

        Ticket updated = ticketRepository.save(ticket);

        historyService.log(
                id,
                HistoryAction.ASSIGNED,
                oldValue,
                assignTo.toString(),
                userId
        );

        // Publish Kafka Event
        TicketAssignedEvent event = new TicketAssignedEvent(
                updated.getId(),
                assignTo,
                updated.getTitle()
        );

        ticketEventProducer.publishTicketAssigned(event);

        return updated;
    }

    // ================= STATUS CHANGE =================

    public Ticket changeStatus(Long id,
            UpdateStatusRequest request,
            String roles,
            Long userId) {

		Ticket ticket = ticketRepository.findByIdAndDeletedFalse(id)
		.orElseThrow(() -> new TicketNotFoundException(id));
		
		TicketStatus oldStatus = ticket.getStatus();
		
		validateTransition(ticket, request.status(), roles);
		
		ticket.setStatus(request.status());
		ticket.setUpdatedAt(LocalDateTime.now());
		
		Ticket updated = ticketRepository.save(ticket);
		
		historyService.log(
		id,
		HistoryAction.STATUS_CHANGED,
		oldStatus.name(),
		request.status().name(),
		userId
		);
		
		// Publish Kafka Event
		TicketStatusChangedEvent event =
	            new TicketStatusChangedEvent(
	                    updated.getId(),
	                    oldStatus.name(),
	                   request.status().name()
	            );
		
		
		ticketEventProducer.publishTicketStatusChanged(event);
		
		return updated;
		}
    // ================= DELETE (SOFT) =================

    public void delete(Long id, String roles, Long userId) {

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));

        if (!roles.contains("ADMIN"))
            throw new UnauthorizedActionException("Only ADMIN can delete");

        ticket.setDeleted(true);
        ticket.setUpdatedAt(LocalDateTime.now());
        ticketRepository.save(ticket);

        historyService.log(
                id,
                HistoryAction.DELETED,
                "false",
                "true",
                userId
        );
    }
    
    public List<TicketHistory> getHistory(Long ticketId,
            Long userId,
            String roles) {

	Ticket ticket = ticketRepository.findById(ticketId)
	.orElseThrow(() -> new TicketNotFoundException(ticketId));
	
	// USER can only view history of their own tickets
	if (roles.contains("USER") && !ticket.getCreatedBy().equals(userId)) {
	throw new UnauthorizedActionException("You can view history only of your tickets");
	}
	
	return historyService.getByTicketId(ticketId);
}

    // ================= RESTORE =================

    public void restore(Long id, String roles, Long userId) {

        if (!roles.contains("ADMIN"))
            throw new UnauthorizedActionException("Only ADMIN can restore");

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));

        ticket.setDeleted(false);
        ticket.setUpdatedAt(LocalDateTime.now());
        ticketRepository.save(ticket);

        historyService.log(
                id,
                HistoryAction.RESTORED,
                "true",
                "false",
                userId
        );
    }

    // ================= COMMENT =================

    public Comment addComment(Long id,
            CommentRequest request,
            Long userId) {

ticketRepository.findByIdAndDeletedFalse(id)
.orElseThrow(() -> new TicketNotFoundException(id));

Comment comment = new Comment();
comment.setTicketId(id);
comment.setMessage(request.message());
comment.setCreatedBy(userId);
comment.setCreatedAt(LocalDateTime.now());

Comment saved = commentRepository.save(comment);

historyService.log(
id,
HistoryAction.COMMENT_ADDED,
null,
request.message(),
userId
);

// Publish Kafka Event
CommentAddedEvent event = new CommentAddedEvent(
id,
userId,
request.message()
);

ticketEventProducer.publishCommentAdded(event);

return saved;
}

    // ================= FILTER =================

    public Page<Ticket> filter(TicketStatus status,
                               Pageable pageable) {

        if (status != null) {
            return ticketRepository.findByStatusAndDeletedFalse(status, pageable);
        }

        return ticketRepository.findByDeletedFalse(pageable);
    }

    // ================= STATUS VALIDATION =================

    private void validateTransition(Ticket ticket,
                                    TicketStatus newStatus,
                                    String roles) {

        TicketStatus current = ticket.getStatus();

        if (current == TicketStatus.OPEN && newStatus == TicketStatus.IN_PROGRESS &&
                (roles.contains("SUPPORT") || roles.contains("ADMIN"))) return;

        if (current == TicketStatus.IN_PROGRESS && newStatus == TicketStatus.RESOLVED &&
                roles.contains("SUPPORT")) return;

        if (current == TicketStatus.RESOLVED && newStatus == TicketStatus.CLOSED &&
                roles.contains("ADMIN")) return;

        if (current == TicketStatus.CLOSED && newStatus == TicketStatus.REOPENED &&
                roles.contains("ADMIN")) return;

        throw new InvalidStatusTransitionException(current.name(), newStatus.name());
    }
    
    private LocalDateTime calculateDueDate(Priority priority) {

        return switch (priority) {
            case LOW -> LocalDateTime.now().plusHours(72);
            case MEDIUM -> LocalDateTime.now().plusHours(24);
            case HIGH -> LocalDateTime.now().plusHours(8);
        };
    }
    
}
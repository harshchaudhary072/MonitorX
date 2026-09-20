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
import org.springframework.cache.annotation.CacheEvict;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Arrays;
import java.util.Objects;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final TicketLookupService ticketLookupService;
    private final CommentRepository commentRepository;
    private final TicketHistoryService historyService;
    private final TicketEventProducer ticketEventProducer;

    public TicketService(TicketRepository ticketRepository,
                         CommentRepository commentRepository,
                         TicketHistoryService historyService,
                         TicketEventProducer producer,
                         TicketLookupService ticketLookupService) {
        this.ticketRepository = ticketRepository;
        this.ticketLookupService = ticketLookupService;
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

        event.setCreatedBy(saved.getCreatedBy());
        ticketEventProducer.publishTicketCreated(event);

        return saved;
    }

    // ================= GET =================

    public Ticket getById(Long id, Long userId, String roles) {
        Ticket ticket = ticketLookupService.getById(id);

        // This check must run even when the lookup returns a cached ticket.
        requireTicketAccess(ticket, userId, roles);

        return ticket;
    }

    // ================= UPDATE DESCRIPTION =================

    @CacheEvict(value = "tickets", key = "#id")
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

    @CacheEvict(value = "tickets", key = "#id")
    public Ticket assign(Long id, Long assignTo, String roles, Long userId) {

        Ticket ticket = ticketRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new TicketNotFoundException(id));

        if (!hasRole(roles, "SUPPORT") && !hasRole(roles, "ADMIN"))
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

    @CacheEvict(value = "tickets", key = "#id")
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
		
		
		event.setCreatedBy(updated.getCreatedBy());
        event.setTitle(updated.getTitle());
        ticketEventProducer.publishTicketStatusChanged(event);
		
		return updated;
		}
    // ================= DELETE (SOFT) =================

    @CacheEvict(value = "tickets", key = "#id")
    public void delete(Long id, String roles, Long userId) {

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));

        if (!hasRole(roles, "ADMIN"))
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
	requireTicketAccess(ticket, userId, roles);
	
	return historyService.getByTicketId(ticketId);
}

    // ================= RESTORE =================

    @CacheEvict(value = "tickets", key = "#id")
    public void restore(Long id, String roles, Long userId) {

        if (!hasRole(roles, "ADMIN"))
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
            Long userId, String roles) {

Ticket ticket = ticketRepository.findByIdAndDeletedFalse(id)
.orElseThrow(() -> new TicketNotFoundException(id));
requireTicketAccess(ticket, userId, roles);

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
    
    //get comments
    public List<Comment> getComments(Long id, Long userId, String roles) {

		Ticket ticket = ticketRepository.findByIdAndDeletedFalse(id)
				.orElseThrow(() -> new TicketNotFoundException(id));

		requireTicketAccess(ticket, userId, roles);

		return commentRepository.findByTicketIdOrderByCreatedAtDesc(id);
	}

    // ================= FILTER =================

    public Page<Ticket> filter(TicketStatus status,
                               Pageable pageable, Long userId, String roles) {

        if (!isStaff(roles)) {
            if (userId == null || !hasRole(roles, "USER")) {
                throw new UnauthorizedActionException("Ticket access denied");
            }
            return status == null
                    ? ticketRepository.findByCreatedByAndDeletedFalse(userId, pageable)
                    : ticketRepository.findByCreatedByAndStatusAndDeletedFalse(userId, status, pageable);
        }

        if (status != null) {
            return ticketRepository.findByStatusAndDeletedFalse(status, pageable);
        }

        return ticketRepository.findByDeletedFalse(pageable);
    }

    // ================= STATUS VALIDATION =================

    private static boolean hasRole(String roles, String expected) {
        return roles != null && Arrays.stream(roles.split(","))
                .map(String::trim).anyMatch(expected::equals);
    }

    private static boolean isStaff(String roles) {
        return hasRole(roles, "ADMIN") || hasRole(roles, "SUPPORT");
    }

    private static void requireTicketAccess(Ticket ticket, Long userId, String roles) {
        if (userId != null && (isStaff(roles)
                || (hasRole(roles, "USER") && Objects.equals(ticket.getCreatedBy(), userId)))) {
            return;
        }
        throw new UnauthorizedActionException("You can access only your tickets");
    }

    private void validateTransition(Ticket ticket,
                                    TicketStatus newStatus,
                                    String roles) {

        TicketStatus current = ticket.getStatus();

        if (current == TicketStatus.OPEN && newStatus == TicketStatus.IN_PROGRESS &&
                (hasRole(roles, "SUPPORT") || hasRole(roles, "ADMIN"))) return;

        if (current == TicketStatus.IN_PROGRESS && newStatus == TicketStatus.RESOLVED &&
                hasRole(roles, "SUPPORT")) return;

        if (current == TicketStatus.RESOLVED && newStatus == TicketStatus.CLOSED &&
                hasRole(roles, "ADMIN")) return;

        if (current == TicketStatus.CLOSED && newStatus == TicketStatus.REOPENED &&
                hasRole(roles, "ADMIN")) return;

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

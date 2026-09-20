package com.monitorx.ticketService.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets", indexes = {
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_priority", columnList = "priority")
})
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;

    @Enumerated(EnumType.STRING)
    private TicketStatus status;

    @Enumerated(EnumType.STRING)
    private Priority priority;

    private Long createdBy;
    private Long assignedTo;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    private LocalDateTime dueDate;
    private boolean overdue;

    private boolean deleted = false; // soft delete

    public Ticket() {}

    // getters and setters
    // (Generate manually in IDE since no Lombok)
    
    public Long getId() {
		return id;
	}
    public void setId(Long id) {
    			this.id = id;
    }
    public String getTitle() {
    			return title;
    }
    
    public void setTitle(String title) {
				this.title = title;
	}
    public String getDescription() {
				return description;
	}
	public void setDescription(String description) {
				this.description = description;
	}
	public TicketStatus getStatus() {
				return status;
	}
	public void setStatus(TicketStatus status) {
				this.status = status;
	}
	public Priority getPriority() {
				return priority;
	}
	public void setPriority(Priority priority) {
				this.priority = priority;
	}
	public Long getCreatedBy() {
				return createdBy;
	}
	public void setCreatedBy(Long createdBy) {
				this.createdBy = createdBy;
	}
	public Long getAssignedTo() {
				return assignedTo;
	}
	public void setAssignedTo(Long assignedTo) {
				this.assignedTo = assignedTo;
	}
	public LocalDateTime getCreatedAt() {
				return createdAt;
	}
	public void setCreatedAt(LocalDateTime createdAt) {
				this.createdAt = createdAt;
	}
	public LocalDateTime getUpdatedAt() {
				return updatedAt;
	}
	public void setUpdatedAt(LocalDateTime updatedAt) {
				this.updatedAt = updatedAt;
	}
	
	public boolean isDeleted() {
		return deleted;
	}
	
	public void setDeleted(boolean deleted) {
		this.deleted = deleted;
	}
	
	public LocalDateTime getDueDate() {
		return dueDate;
	}
	
	public void setDueDate(LocalDateTime dueDate) {
		this.dueDate = dueDate;
	}
	
	public boolean isOverdue() {
		return overdue;
	}
	
	public void setOverdue(boolean overdue) {
		this.overdue = overdue;
	}
	

	
	
	
}
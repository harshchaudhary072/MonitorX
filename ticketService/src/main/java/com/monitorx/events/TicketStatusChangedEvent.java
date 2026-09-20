package com.monitorx.events;

public class TicketStatusChangedEvent {
    private String title;
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    private Long createdBy;
    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
    private String eventId;
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    private Long ticketId;
    private String oldStatus;
    private String newStatus;
    
    public TicketStatusChangedEvent(Long ticketId, String oldStatus, String newStatus) {
        this.eventId = java.util.UUID.randomUUID().toString();
    			this.ticketId = ticketId;
    			this.oldStatus = oldStatus;
    			this.newStatus = newStatus;
    }
    
    public TicketStatusChangedEvent() {}
    
    public Long getTicketId() {
		return ticketId;
	}
    
    public void setTicketId(Long ticketId) {
				this.ticketId = ticketId;
	}
    
    public String getOldStatus() {
				return oldStatus;
	}
	
	public void setOldStatus(String oldStatus) {
				this.oldStatus = oldStatus;
	}
	
	public String getNewStatus() {
				return newStatus;
	}
	
	public void setNewStatus(String newStatus) {
				this.newStatus = newStatus;
	}

}
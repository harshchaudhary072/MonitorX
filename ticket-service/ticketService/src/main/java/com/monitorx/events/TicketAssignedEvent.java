package com.monitorx.events;

public class TicketAssignedEvent {

    private Long ticketId;
    private Long assignedTo;
    private String title;
    
    public TicketAssignedEvent(Long ticketId, Long assignedTo, String title) {
		this.ticketId = ticketId;
		this.assignedTo = assignedTo;
		this.title = title;
				}
		
    
    public TicketAssignedEvent() {}
    
    public Long getTicketId() {
		return ticketId;
	}
    
    public void setTicketId(Long ticketId) {
    			this.ticketId = ticketId;
    }
    
    public Long getAssignedTo() {
    			return assignedTo;
    }

    
    public void setAssignedTo(Long assigned
    					) {
				this.assignedTo = assignedTo;
	}
    
    public String getTitle() {
				return title;
	}
	
	public void setTitle(String title) {
				this.title = title;
	}
}
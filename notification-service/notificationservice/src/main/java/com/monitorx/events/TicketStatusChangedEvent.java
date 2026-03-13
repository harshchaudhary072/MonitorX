package com.monitorx.events;

public class TicketStatusChangedEvent {

    private Long ticketId;
    private String oldStatus;
    private String newStatus;
    
    public TicketStatusChangedEvent(Long ticketId, String oldStatus, String newStatus) {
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
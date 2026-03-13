package com.monitorx.events;

public class CommentAddedEvent {

    private Long ticketId;
    private Long userId;
    private String comment;
    
    public CommentAddedEvent(Long ticketId, Long userId, String comment) {
    					this.ticketId = ticketId;
    					this.userId = userId;
    					this.comment = comment;
    }
    
    public CommentAddedEvent() {}
    
    public Long getTicketId() {
		return ticketId;
	}
    
    public void setTicketId(Long ticketId) {
				this.ticketId = ticketId;
	}
	
	public Long getUserId() {
				return userId;
	}
	
	public void setUserId(Long userId) {
				this.userId = userId;
	}
	
	public String getComment() {
				return comment;
	}
	
	public void setComment(String comment) {
				this.comment = comment;
	}
}

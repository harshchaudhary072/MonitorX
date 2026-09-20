package com.monitorx.events;

public class TicketCreatedEvent {
    private Long createdBy;
    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
    private String eventId;
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    private Long ticketId;
    private String title;
    private String priority;
    private String status;

    public TicketCreatedEvent() {}

    public TicketCreatedEvent(Long ticketId, String title, String priority, String status) {
        this.eventId = java.util.UUID.randomUUID().toString();
        this.ticketId = ticketId;
        this.title = title;
        this.priority = priority;
        this.status = status;
    }

    public Long getTicketId() {
        return ticketId;
    }

    public void setTicketId(Long ticketId) {
        this.ticketId = ticketId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
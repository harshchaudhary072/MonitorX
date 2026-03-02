package com.monitorx.ticketService.dto;

import com.monitorx.ticketService.entity.Priority;

public class TicketRequest {

    private String title;
    private String description;
    private Priority priority;

    public TicketRequest() {}

    public TicketRequest(String title, String description, Priority priority) {
        this.title = title;
        this.description = description;
        this.priority = priority;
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

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }
}
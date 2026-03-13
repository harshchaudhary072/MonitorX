package com.monitorx.notificationservice.service;

import org.springframework.stereotype.Service;

import com.monitorx.events.CommentAddedEvent;
import com.monitorx.events.TicketAssignedEvent;
import com.monitorx.events.TicketCreatedEvent;
import com.monitorx.events.TicketStatusChangedEvent;

@Service
public class NotificationService{

    public void handleTicketCreated(TicketCreatedEvent event) {

        System.out.println("🔔 New Ticket Created");

        System.out.println("Ticket ID: " + event.getTicketId());
        System.out.println("Title: " + event.getTitle());
        System.out.println("Priority: " + event.getPriority());
        System.out.println("Status: " + event.getStatus());
    }

    public void handleTicketAssigned(TicketAssignedEvent event) {

        System.out.println("🔔 Ticket Assigned");

        System.out.println("Ticket ID: " + event.getTicketId());
        System.out.println("Assigned To: " + event.getAssignedTo());
    }

    public void handleStatusChanged(TicketStatusChangedEvent event) { 

        System.out.println("🔔 Ticket Status Changed");

        System.out.println("Ticket ID: " + event.getTicketId());
        System.out.println("Old Status: " + event.getOldStatus());
        System.out.println("New Status: " + event.getNewStatus());
    }

    public void handleCommentAdded(CommentAddedEvent event) {

        System.out.println("🔔 New Comment Added");

        System.out.println("Ticket ID: " + event.getTicketId());
        System.out.println("User ID: " + event.getUserId());
        System.out.println("Comment: " + event.getComment());
    }
}
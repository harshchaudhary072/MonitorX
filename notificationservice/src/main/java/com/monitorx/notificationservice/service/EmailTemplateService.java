package com.monitorx.notificationservice.service;

import com.monitorx.events.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

@Service
public class EmailTemplateService {
    private final String ticketUrl;

    public EmailTemplateService(@Value("${monitorx.mail.ticket-url}") String ticketUrl) {
        this.ticketUrl = ticketUrl.replaceAll("/+$", "");
    }

    public EmailContent ticketCreated(TicketCreatedEvent event) {
        return content("MonitorX ticket #" + event.getTicketId() + " received", "We received your ticket",
                event.getTicketId(), event.getTitle(), "Priority: " + event.getPriority() + "\nStatus: " + event.getStatus());
    }

    public EmailContent ticketAssigned(TicketAssignedEvent event) {
        return content("MonitorX ticket #" + event.getTicketId() + " assigned to you", "A ticket was assigned to you",
                event.getTicketId(), event.getTitle(), "Open the ticket to review and begin work.");
    }

    public EmailContent statusChanged(TicketStatusChangedEvent event) {
        return content("MonitorX ticket #" + event.getTicketId() + " is now " + event.getNewStatus(),
                "Your ticket status changed", event.getTicketId(), event.getTitle(),
                "Status changed from " + event.getOldStatus() + " to " + event.getNewStatus() + ".");
    }

    private EmailContent content(String subject, String heading, Long ticketId, String title, String details) {
        String displayTitle = title == null ? "Ticket #" + ticketId : title;
        String link = ticketUrl + "/" + ticketId;
        String plain = heading + "\n\n" + displayTitle + "\n" + details + "\n\nView ticket: " + link;
        String html = """
                <!doctype html><html><body style="font-family:Arial,sans-serif;color:#1f2937">
                <div style="max-width:600px;margin:auto;padding:24px;border:1px solid #e5e7eb;border-radius:10px">
                  <h2 style="margin-top:0">%s</h2><p><strong>%s</strong></p>
                  <p style="white-space:pre-line">%s</p>
                  <p><a href="%s" style="background:#2563eb;color:white;padding:10px 16px;text-decoration:none;border-radius:6px">View ticket</a></p>
                  <p style="font-size:12px;color:#6b7280">This is an automated MonitorX notification.</p>
                </div></body></html>
                """.formatted(escape(heading), escape(displayTitle), escape(details), escape(link));
        return new EmailContent(subject, plain, html);
    }

    private static String escape(String value) { return HtmlUtils.htmlEscape(value == null ? "" : value); }
}

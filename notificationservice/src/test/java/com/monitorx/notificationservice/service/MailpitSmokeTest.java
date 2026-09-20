package com.monitorx.notificationservice.service;

import com.monitorx.events.TicketCreatedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.mail.javamail.JavaMailSenderImpl;

@EnabledIfSystemProperty(named = "runMailpitSmoke", matches = "true")
class MailpitSmokeTest {
    @Test
    void sendsRenderedEmailToLocalInbox() {
        JavaMailSenderImpl transport = new JavaMailSenderImpl();
        transport.setHost("127.0.0.1");
        transport.setPort(1025);
        EmailSender sender = new EmailSender(transport, "no-reply@monitorx.local");
        EmailTemplateService templates = new EmailTemplateService("http://localhost:3000/tickets");
        var event = new TicketCreatedEvent(999L, "Local inbox verification", "HIGH", "OPEN");
        sender.send("developer@monitorx.local", templates.ticketCreated(event));
    }
}

package com.monitorx.notificationservice.service;

import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;

@Service
public class EmailSender {
    private final JavaMailSender mailSender;
    private final String from;

    public EmailSender(JavaMailSender mailSender, @Value("${monitorx.mail.from}") String from) {
        this.mailSender = mailSender;
        this.from = from;
    }

    public void send(String recipient, EmailContent content) {
        var message = mailSender.createMimeMessage();
        try {
            var helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(from);
            helper.setTo(recipient);
            helper.setSubject(content.subject());
            helper.setText(content.plainText(), content.html());
        } catch (MessagingException ex) {
            throw new IllegalStateException("Could not build notification email", ex);
        }
        mailSender.send(message);
    }
}

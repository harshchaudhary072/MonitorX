package com.monitorx.notificationservice.service;

import com.monitorx.events.TicketCreatedEvent;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class EmailTemplateServiceTests {
    @Test
    void escapesUserTextAndIncludesPlainTextAlternative() {
        var service = new EmailTemplateService("http://localhost:3000/tickets/");
        var event = new TicketCreatedEvent(7L, "<script>alert(1)</script>", "HIGH", "OPEN");
        EmailContent email = service.ticketCreated(event);
        assertThat(email.html()).doesNotContain("<script>").contains("&lt;script&gt;");
        assertThat(email.plainText()).contains("<script>alert(1)</script>")
                .contains("http://localhost:3000/tickets/7");
    }
}

package com.monitorx.ticketService.config;

import java.time.LocalDateTime;

import com.monitorx.ticketService.entity.Priority;
import com.monitorx.ticketService.entity.Ticket;
import com.monitorx.ticketService.entity.TicketStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RedisCacheConfigTests {

    @Test
    void cachedTicketRetainsItsTypeAndDateTimeFields() {
        Ticket ticket = new Ticket();
        ticket.setId(42L);
        ticket.setTitle("Cache regression");
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setPriority(Priority.HIGH);
        ticket.setCreatedAt(LocalDateTime.of(2026, 9, 19, 13, 5, 10, 123456789));
        ticket.setUpdatedAt(ticket.getCreatedAt().plusMinutes(1));
        ticket.setDueDate(ticket.getCreatedAt().plusDays(1));

        var values = new RedisCacheConfig().cacheConfiguration().getValueSerializationPair();
        Object restored = values.read(values.write(ticket));

        assertThat(restored).isInstanceOf(Ticket.class);
        assertThat(restored).usingRecursiveComparison().isEqualTo(ticket);
    }

    @Test
    void cachedTicketAllowsUnsetOptionalDates() {
        Ticket ticket = new Ticket();
        ticket.setId(43L);
        ticket.setCreatedAt(LocalDateTime.of(2026, 9, 19, 13, 5));

        var values = new RedisCacheConfig().cacheConfiguration().getValueSerializationPair();
        Object restored = values.read(values.write(ticket));

        assertThat(restored).isInstanceOf(Ticket.class);
        assertThat(restored).usingRecursiveComparison().isEqualTo(ticket);
    }
}

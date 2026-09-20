package com.monitorx.ticketService.service;

import com.monitorx.ticketService.entity.Ticket;
import com.monitorx.ticketService.exception.UnauthorizedActionException;
import com.monitorx.ticketService.kafka.TicketEventProducer;
import com.monitorx.ticketService.repository.CommentRepository;
import com.monitorx.ticketService.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = TicketOwnershipCacheTests.Config.class)
class TicketOwnershipCacheTests {

    @Autowired private TicketService service;
    @Autowired private TicketRepository repository;
    @Autowired private CacheManager cacheManager;
    private Ticket ticket;

    @BeforeEach
    void setUp() {
        cacheManager.getCache("tickets").clear();
        reset(repository);
        ticket = new Ticket();
        ticket.setId(2L);
        ticket.setCreatedBy(10L);
        when(repository.findByIdAndDeletedFalse(2L)).thenReturn(Optional.of(ticket));
    }

    @Test
    void ownerCanReadTwiceWithOnlyOneDatabaseLookup() {
        assertThat(service.getById(2L, 10L, "USER")).isSameAs(ticket);
        assertThat(service.getById(2L, 10L, "USER")).isSameAs(ticket);
        verify(repository, times(1)).findByIdAndDeletedFalse(2L);
    }

    @Test
    void anotherUserCannotReadTicketCachedByOwner() {
        service.getById(2L, 10L, "USER");
        assertThatThrownBy(() -> service.getById(2L, 20L, "USER"))
                .isInstanceOf(UnauthorizedActionException.class);
        verify(repository, times(1)).findByIdAndDeletedFalse(2L);
    }

    @Test
    void anotherUserCannotReadTicketCachedByAdmin() {
        assertThat(service.getById(2L, 30L, "ADMIN")).isSameAs(ticket);
        assertThatThrownBy(() -> service.getById(2L, 20L, "USER"))
                .isInstanceOf(UnauthorizedActionException.class);
        assertThat(service.getById(2L, 40L, "SUPPORT")).isSameAs(ticket);
        verify(repository, times(1)).findByIdAndDeletedFalse(2L);
    }

    @Test
    void unauthorizedUserIsRejectedOnCacheMissAndSubsequentHit() {
        assertThatThrownBy(() -> service.getById(2L, 20L, "USER"))
                .isInstanceOf(UnauthorizedActionException.class);
        assertThatThrownBy(() -> service.getById(2L, 20L, "USER"))
                .isInstanceOf(UnauthorizedActionException.class);
        assertThat(service.getById(2L, 10L, "USER")).isSameAs(ticket);
        verify(repository, times(1)).findByIdAndDeletedFalse(2L);
    }

    @Configuration
    @EnableCaching
    @Import({TicketService.class, TicketLookupService.class})
    static class Config {
        @Bean CacheManager cacheManager() { return new ConcurrentMapCacheManager("tickets"); }
        @Bean TicketRepository ticketRepository() { return mock(TicketRepository.class); }
        @Bean CommentRepository commentRepository() { return mock(CommentRepository.class); }
        @Bean TicketHistoryService ticketHistoryService() { return mock(TicketHistoryService.class); }
        @Bean TicketEventProducer ticketEventProducer() { return mock(TicketEventProducer.class); }
    }
}

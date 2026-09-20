package com.monitorx.ticketService.security;

import com.monitorx.ticketService.config.SecurityConfig;
import com.monitorx.ticketService.controller.TicketController;
import com.monitorx.ticketService.entity.*;
import com.monitorx.ticketService.kafka.TicketEventProducer;
import com.monitorx.ticketService.repository.*;
import com.monitorx.ticketService.service.*;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = TicketController.class, properties = "jwt.secret=monitorx-test-key-only-not-for-production-1234567890123456789012345")
@Import({SecurityConfig.class, TicketJwtService.class, TicketService.class, TicketLookupService.class})
class TicketAccessControlTests {
    private static final String SECRET = "monitorx-test-key-only-not-for-production-1234567890123456789012345";
    @Autowired private MockMvc mvc;
    @MockitoBean private TicketRepository tickets;
    @MockitoBean private CommentRepository comments;
    @MockitoBean private TicketHistoryService history;
    @MockitoBean private TicketEventProducer events;
    private Ticket ticket;

    @BeforeEach
    void setUp() {
        ticket = new Ticket();
        ticket.setId(2L);
        ticket.setCreatedBy(10L);
        ticket.setStatus(TicketStatus.OPEN);
    }

    private String token(Long id, List<String> roles, Date expiration, String secret) {
        return Jwts.builder().setSubject("user@example.test").claim("userId", id)
                .claim("roles", roles).setExpiration(expiration)
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8))).compact();
    }

    private String bearer(Long id, String... roles) {
        return "Bearer " + token(id, List.of(roles), new Date(System.currentTimeMillis() + 60000), SECRET);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/tickets", "/api/tickets/2", "/api/tickets/2/comments", "/api/tickets/2/history"})
    void forgedIdentityHeadersWithoutTokenAreRejected(String path) throws Exception {
        mvc.perform(get(path).header("X-User-Id", "10").header("X-User-Roles", "ADMIN"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(tickets, comments, history, events);
    }

    @Test
    void unauthenticatedWritesAreRejected() throws Exception {
        mvc.perform(post("/api/tickets/2/comments").header("X-User-Id", "10")
                .contentType(MediaType.APPLICATION_JSON).content("{\"message\":\"test\"}"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(tickets, comments, history, events);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Bearer invalid", "Bearer ", "Basic invalid"})
    void malformedTokensAreRejected(String authorization) throws Exception {
        mvc.perform(get("/api/tickets/2").header("Authorization", authorization))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(tickets);
    }

    @Test
    void expiredAndWronglySignedTokensAreRejected() throws Exception {
        String expired = token(10L, List.of("USER"), new Date(System.currentTimeMillis() - 60000), SECRET);
        String forged = token(10L, List.of("ADMIN"), new Date(System.currentTimeMillis() + 60000),
                "a-different-test-key-not-for-production-123456789012345678901234567");
        for (String jwt : List.of(expired, forged)) {
            mvc.perform(get("/api/tickets/2").header("Authorization", "Bearer " + jwt))
                    .andExpect(status().isUnauthorized());
        }
        verifyNoInteractions(tickets);
    }

    @Test
    void missingIdentityExpirationOrRolesAreRejected() throws Exception {
        List<String> invalid = List.of(
                token(null, List.of("USER"), new Date(System.currentTimeMillis() + 60000), SECRET),
                token(10L, List.of("USER"), null, SECRET),
                token(10L, List.of(), new Date(System.currentTimeMillis() + 60000), SECRET),
                token(10L, List.of("NOT_ADMIN"), new Date(System.currentTimeMillis() + 60000), SECRET));
        for (String jwt : invalid) {
            mvc.perform(get("/api/tickets/2").header("Authorization", "Bearer " + jwt))
                    .andExpect(status().isUnauthorized());
        }
        verifyNoInteractions(tickets);
    }

    @Test
    void ownerCanReadUsingOnlyBearerToken() throws Exception {
        when(tickets.findByIdAndDeletedFalse(2L)).thenReturn(Optional.of(ticket));
        mvc.perform(get("/api/tickets/2").header("Authorization", bearer(10L, "USER")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(2));
    }

    @Test
    void signedUserCannotImpersonateOwnerOrAdminUsingHeaders() throws Exception {
        when(tickets.findByIdAndDeletedFalse(2L)).thenReturn(Optional.of(ticket));
        mvc.perform(get("/api/tickets/2").header("Authorization", bearer(20L, "USER"))
                .header("X-User-Id", "10").header("X-User-Roles", "ADMIN"))
                .andExpect(status().isForbidden());
    }

    @Test
    void listAndCountAreScopedToTokenUser() throws Exception {
        when(tickets.findByCreatedByAndDeletedFalse(eq(10L), any(Pageable.class)))
                .thenAnswer(call -> new PageImpl<>(List.of(ticket), call.getArgument(1), 1));
        mvc.perform(get("/api/tickets").header("Authorization", bearer(10L, "USER"))
                .header("X-User-Id", "20").header("X-User-Roles", "ADMIN"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].createdBy").value(10))
                .andExpect(jsonPath("$.totalElements").value(1));
        verify(tickets).findByCreatedByAndDeletedFalse(eq(10L), any(Pageable.class));
        verifyNoMoreInteractions(tickets);
    }

    @Test
    void statusFilterStillScopesResultsToOwner() throws Exception {
        when(tickets.findByCreatedByAndStatusAndDeletedFalse(eq(10L), eq(TicketStatus.OPEN), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(ticket)));
        mvc.perform(get("/api/tickets").param("status", "OPEN").header("Authorization", bearer(10L, "USER")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].id").value(2));
        verify(tickets).findByCreatedByAndStatusAndDeletedFalse(eq(10L), eq(TicketStatus.OPEN), any(Pageable.class));
        verifyNoMoreInteractions(tickets);
    }

    @ParameterizedTest
    @ValueSource(strings = {"ADMIN", "SUPPORT"})
    void staffCanListAllTicketsEvenWithUserRole(String role) throws Exception {
        when(tickets.findByDeletedFalse(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(ticket)));
        mvc.perform(get("/api/tickets").header("Authorization", bearer(20L, "USER", role)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].createdBy").value(10));
        verify(tickets).findByDeletedFalse(any(Pageable.class));
    }

    @Test
    void userCannotReadOrPostCommentsOnAnotherUsersTicket() throws Exception {
        when(tickets.findByIdAndDeletedFalse(2L)).thenReturn(Optional.of(ticket));
        mvc.perform(get("/api/tickets/2/comments").header("Authorization", bearer(20L, "USER")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/tickets/2/comments").header("Authorization", bearer(20L, "USER"))
                .header("X-User-Id", "10").header("X-User-Roles", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON).content("{\"message\":\"forbidden\"}"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(comments, history, events);
    }

    @ParameterizedTest
    @ValueSource(strings = {"USER", "ADMIN", "SUPPORT"})
    void ownerOrStaffCanCommentWithVerifiedAuthor(String role) throws Exception {
        long author = role.equals("USER") ? 10L : 20L;
        when(tickets.findByIdAndDeletedFalse(2L)).thenReturn(Optional.of(ticket));
        when(comments.save(any(Comment.class))).thenAnswer(call -> call.getArgument(0));
        mvc.perform(post("/api/tickets/2/comments").header("Authorization", bearer(author, role))
                .header("X-User-Id", "999")
                .contentType(MediaType.APPLICATION_JSON).content("{\"message\":\"allowed\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.createdBy").value(author));
        verify(comments).save(argThat(comment -> comment.getCreatedBy().equals(author)));
        verify(history).log(eq(2L), eq(HistoryAction.COMMENT_ADDED), isNull(), eq("allowed"), eq(author));
        verify(events).publishCommentAdded(any());
    }

    @Test
    void forgedAdminHeaderCannotDeleteTicket() throws Exception {
        when(tickets.findById(2L)).thenReturn(Optional.of(ticket));
        mvc.perform(delete("/api/tickets/2").header("Authorization", bearer(10L, "USER"))
                .header("X-User-Roles", "ADMIN"))
                .andExpect(status().isForbidden());
        assertThat(ticket.isDeleted()).isFalse();
        verify(tickets, never()).save(any());
        verifyNoInteractions(history, events);
    }
}

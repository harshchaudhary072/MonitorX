package com.monitorx.ticketService.controller;

import com.monitorx.ticketService.dto.*;
import com.monitorx.ticketService.entity.*;
import com.monitorx.ticketService.security.TicketPrincipal;
import com.monitorx.ticketService.service.TicketService;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
@SecurityRequirement(name = "bearerAuth")
public class TicketController {
    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = service;
    }

    @PostMapping
    public Ticket create(@AuthenticationPrincipal TicketPrincipal user,
                         @RequestBody @Valid TicketRequest request) {
        return service.create(request, user.userId());
    }

    @GetMapping("/{id}")
    public Ticket get(@PathVariable Long id, @AuthenticationPrincipal TicketPrincipal user) {
        return service.getById(id, user.userId(), user.rolesHeader());
    }

    @PutMapping("/{id}/description")
    public Ticket updateDescription(@PathVariable Long id, @AuthenticationPrincipal TicketPrincipal user,
                                    @RequestBody @Valid UpdateDescriptionRequest request) {
        return service.updateDescription(id, request, user.userId());
    }

    @PutMapping("/{id}/assign/{assignTo}")
    public Ticket assign(@PathVariable Long id, @PathVariable Long assignTo,
                         @AuthenticationPrincipal TicketPrincipal user) {
        return service.assign(id, assignTo, user.rolesHeader(), user.userId());
    }

    @PutMapping("/{id}/status")
    public Ticket changeStatus(@PathVariable Long id, @AuthenticationPrincipal TicketPrincipal user,
                               @RequestBody @Valid UpdateStatusRequest request) {
        return service.changeStatus(id, request, user.rolesHeader(), user.userId());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal TicketPrincipal user) {
        service.delete(id, user.rolesHeader(), user.userId());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/restore")
    public ResponseEntity<Void> restore(@PathVariable Long id, @AuthenticationPrincipal TicketPrincipal user) {
        service.restore(id, user.rolesHeader(), user.userId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/comments")
    public Comment addComment(@PathVariable Long id, @AuthenticationPrincipal TicketPrincipal user,
                              @RequestBody @Valid CommentRequest request) {
        return service.addComment(id, request, user.userId(), user.rolesHeader());
    }

    @GetMapping("/{id}/comments")
    public List<Comment> getComments(@PathVariable Long id, @AuthenticationPrincipal TicketPrincipal user) {
        return service.getComments(id, user.userId(), user.rolesHeader());
    }

    @GetMapping
    public Page<Ticket> filter(@RequestParam(required = false) TicketStatus status, Pageable pageable,
                               @AuthenticationPrincipal TicketPrincipal user) {
        return service.filter(status, pageable, user.userId(), user.rolesHeader());
    }

    @GetMapping("/{id}/history")
    public List<TicketHistory> getHistory(@PathVariable Long id, @AuthenticationPrincipal TicketPrincipal user) {
        return service.getHistory(id, user.userId(), user.rolesHeader());
    }
}

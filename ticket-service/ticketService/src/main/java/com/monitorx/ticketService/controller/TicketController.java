package com.monitorx.ticketService.controller;

import com.monitorx.ticketService.dto.*;
import com.monitorx.ticketService.entity.*;
import com.monitorx.ticketService.service.TicketService;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = service;
    }

    // ================= CREATE =================

    @PostMapping
    public Ticket create(@RequestHeader("X-User-Id") Long userId,
                         @RequestBody @Valid TicketRequest request) {
        return service.create(request, userId);
    }

    // ================= GET =================

    @GetMapping("/{id}")
    public Ticket get(@PathVariable Long id,
                      @RequestHeader("X-User-Id") Long userId,
                      @RequestHeader("X-User-Roles") String roles) {
        return service.getById(id, userId, roles);
    }

    // ================= UPDATE DESCRIPTION =================

    @PutMapping("/{id}/description")
    public Ticket updateDescription(@PathVariable Long id,
                                    @RequestHeader("X-User-Id") Long userId,
                                    @RequestBody @Valid UpdateDescriptionRequest request) {
        return service.updateDescription(id, request, userId);
    }

    // ================= ASSIGN =================

    @PutMapping("/{id}/assign/{assignTo}")
    public Ticket assign(@PathVariable Long id,
                         @PathVariable Long assignTo,
                         @RequestHeader("X-User-Roles") String roles,
                         @RequestHeader("X-User-Id") Long userId) {
        return service.assign(id, assignTo, roles, userId);
    }

    // ================= CHANGE STATUS =================

    @PutMapping("/{id}/status")
    public Ticket changeStatus(@PathVariable Long id,
                               @RequestHeader("X-User-Roles") String roles,
                               @RequestHeader("X-User-Id") Long userId,
                               @RequestBody @Valid UpdateStatusRequest request) {
        return service.changeStatus(id, request, roles, userId);
    }

    // ================= DELETE (SOFT) =================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       @RequestHeader("X-User-Roles") String roles,
                                       @RequestHeader("X-User-Id") Long userId) {

        service.delete(id, roles, userId);
        return ResponseEntity.ok().build();
    }

    // ================= RESTORE =================

    @PutMapping("/{id}/restore")
    public ResponseEntity<Void> restore(@PathVariable Long id,
                                        @RequestHeader("X-User-Roles") String roles,
                                        @RequestHeader("X-User-Id") Long userId) {

        service.restore(id, roles, userId);
        return ResponseEntity.ok().build();
    }

    // ================= ADD COMMENT =================

    @PostMapping("/{id}/comments")
    public Comment addComment(@PathVariable Long id,
                              @RequestHeader("X-User-Id") Long userId,
                              @RequestBody @Valid CommentRequest request) {
        return service.addComment(id, request, userId);
    }

    // ================= FILTER =================

    @GetMapping
    public Page<Ticket> filter(@RequestParam(required = false) TicketStatus status,
                               Pageable pageable) {
        return service.filter(status, pageable);
    }
    
    @GetMapping("/{id}/history")
    public List<TicketHistory> getHistory(@PathVariable Long id,
                                          @RequestHeader("X-User-Id") Long userId,
                                          @RequestHeader("X-User-Roles") String roles) {
        return service.getHistory(id, userId, roles);
    }
}
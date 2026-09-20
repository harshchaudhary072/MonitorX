package com.monitorx.ticketService.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.monitorx.ticketService.entity.Comment;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByTicketId(Long ticketId);
    
    List<Comment> findByTicketIdOrderByCreatedAtDesc(Long ticketId);
}
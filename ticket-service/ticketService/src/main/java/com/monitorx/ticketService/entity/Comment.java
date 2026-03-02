package com.monitorx.ticketService.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long ticketId;
    private String commentText;
    private String commentedBy;
    private LocalDateTime createdAt;

    public Comment() {}

    public Comment(Long id, Long ticketId, String commentText,
                   String commentedBy, LocalDateTime createdAt) {
        this.id = id;
        this.ticketId = ticketId;
        this.commentText = commentText;
        this.commentedBy = commentedBy;
        this.createdAt = createdAt;
    }

    // Getters & Setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getTicketId() { return ticketId; }
    public void setTicketId(Long ticketId) { this.ticketId = ticketId; }

    public String getCommentText() { return commentText; }
    public void setCommentText(String commentText) { this.commentText = commentText; }

    public String getCommentedBy() { return commentedBy; }
    public void setCommentedBy(String commentedBy) { this.commentedBy = commentedBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
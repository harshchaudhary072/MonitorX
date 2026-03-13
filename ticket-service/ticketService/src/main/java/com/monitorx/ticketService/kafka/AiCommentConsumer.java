package com.monitorx.ticketService.kafka;

import com.monitorx.events.TicketAiCommentEvent;
import com.monitorx.ticketService.entity.Comment;
import com.monitorx.ticketService.repository.CommentRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class AiCommentConsumer {

    private final CommentRepository commentRepository;

    public AiCommentConsumer(CommentRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    @KafkaListener(topics = "ticket-ai-comment")
    public void consumeAiComment(TicketAiCommentEvent event) {

        Comment comment = new Comment();

        comment.setTicketId(event.ticketId());
        comment.setMessage("🤖 AI Suggestion: " + event.message());
        comment.setCreatedBy(0L);
        comment.setCreatedAt(LocalDateTime.now());

        commentRepository.save(comment);
    }
}
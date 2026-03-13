package com.monitorx.ai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AiAnalysisService {

    private final ChatClient chatClient;

    public AiAnalysisService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String generateSuggestion(String title, String priority) {

        String prompt = """
        A user has created a support ticket.

        Title: %s
        Priority: %s

        Suggest a short solution in 2 sentences.
        """.formatted(title, priority);

        return chatClient
                .prompt(prompt)
                .call()
                .content();
    }
}
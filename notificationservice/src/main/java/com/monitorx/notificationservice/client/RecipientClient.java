package com.monitorx.notificationservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class RecipientClient {
    private final RestClient client;
    private final String serviceToken;

    public RecipientClient(RestClient.Builder builder,
            @Value("${monitorx.auth-service-url}") String authServiceUrl,
            @Value("${monitorx.notification-service-token}") String serviceToken) {
        this.client = builder.baseUrl(authServiceUrl).build();
        this.serviceToken = serviceToken;
    }

    public UserContact find(Long userId) {
        if (userId == null) throw new IllegalArgumentException("Notification event has no recipient user ID");
        UserContact contact = client.get()
                .uri("/api/internal/users/{id}/contact", userId)
                .header("X-Service-Token", serviceToken)
                .retrieve().body(UserContact.class);
        if (contact == null || contact.email() == null || contact.email().isBlank()) {
            throw new IllegalStateException("Recipient has no email address");
        }
        return contact;
    }
}

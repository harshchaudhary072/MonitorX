package com.monitorx.authservice.controller;

import com.monitorx.authservice.dto.UserContactResponse;
import com.monitorx.authservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@RestController
@RequestMapping("/api/internal/users")
public class InternalUserController {
    private final UserRepository users;
    private final byte[] expectedTokenHash;

    public InternalUserController(UserRepository users,
                                  @Value("${notifications.service-token}") String serviceToken) {
        this.users = users;
        this.expectedTokenHash = sha256(serviceToken);
    }

    @GetMapping("/{id}/contact")
    public UserContactResponse getContact(@PathVariable Long id,
            @RequestHeader(value = "X-Service-Token", required = false) String serviceToken) {
        if (serviceToken == null || !MessageDigest.isEqual(expectedTokenHash, sha256(serviceToken))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid service credential");
        }
        var user = users.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return new UserContactResponse(user.getId(), user.getEmail(), user.isEnabled());
    }

    private static byte[] sha256(String value) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
        } catch (java.security.NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}

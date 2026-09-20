package com.monitorx.gateway.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTests {
    private static final String SECRET = "monitorx-test-key-only-not-for-production-1234567890123456789012345";

    @Test
    void sharedKeyValidatesIdentityAndRejectsInvalidTokens() {
        var service = new JwtService(SECRET);
        String token = Jwts.builder().subject("user@example.test").claim("userId", 10L)
                .claim("roles", List.of("USER")).expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8))).compact();
        assertThat(service.isTokenValid(token)).isTrue();
        assertThat(service.extractUserId(token)).isEqualTo(10L);
        assertThat(service.extractRoles(token)).containsExactly("USER");
        assertThat(service.isTokenValid("malformed")).isFalse();
        assertThat(new JwtService("different-test-key-123456789012345678901234567890123456789012345678")
                .isTokenValid(token)).isFalse();
    }
}

package com.monitorx.authservice.security;

import com.monitorx.authservice.entity.*;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Set;
import static org.assertj.core.api.Assertions.*;

class JwtServiceTests {
    private static final String SECRET = "monitorx-test-key-only-not-for-production-1234567890123456789012345";

    @Test
    void generatedTokenRetainsIdentityAndServerSelectedRoles() {
        var service = new JwtService(SECRET);
        var user = new User("user@example.test", "hash", Set.of(new Role(RoleType.USER)), true);
        ReflectionTestUtils.setField(user, "id", 10L);
        String token = service.generateToken(user);
        assertThat(service.extractUserId(token)).isEqualTo(10L);
        assertThat(service.extractUsername(token)).isEqualTo("user@example.test");
        assertThat(service.extractRoles(token)).containsExactly("USER");
        assertThat(service.isTokenValid(token, "user@example.test")).isTrue();
        assertThatThrownBy(() -> new JwtService("different-test-key-123456789012345678901234567890123456789012345678")
                .extractUsername(token)).isInstanceOf(io.jsonwebtoken.JwtException.class);
    }
}

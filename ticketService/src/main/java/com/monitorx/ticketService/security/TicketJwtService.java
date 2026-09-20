package com.monitorx.ticketService.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class TicketJwtService {
    private static final Set<String> ALLOWED_ROLES = Set.of("USER", "SUPPORT", "ADMIN");
    private final SecretKey key;

    public TicketJwtService(@Value("${jwt.secret}") String secret) {
        key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public TicketPrincipal authenticate(String token) {
        Claims claims = Jwts.parserBuilder().setSigningKey(key).build()
                .parseClaimsJws(token).getBody();
        Long userId = claims.get("userId", Long.class);
        String email = claims.getSubject();
        if (userId == null || userId <= 0 || email == null || email.isBlank()
                || claims.getExpiration() == null) {
            throw new JwtException("Required identity claims are missing");
        }
        Object roleClaim = claims.get("roles");
        if (!(roleClaim instanceof List<?> roleList) || roleList.isEmpty()) {
            throw new JwtException("Roles are missing");
        }
        Set<String> roles = new HashSet<>();
        for (Object role : roleList) {
            if (!(role instanceof String name) || !ALLOWED_ROLES.contains(name)) {
                throw new JwtException("Invalid role");
            }
            roles.add(name);
        }
        return new TicketPrincipal(userId, email, roles);
    }
}

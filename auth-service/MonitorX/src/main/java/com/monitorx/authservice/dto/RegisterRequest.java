package com.monitorx.authservice.dto;

import java.util.Set;

public record RegisterRequest(
        String email,
        String password,
        Set<String> roles
) {}
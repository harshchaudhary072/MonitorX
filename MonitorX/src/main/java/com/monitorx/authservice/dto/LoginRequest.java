package com.monitorx.authservice.dto;


public record LoginRequest(
        String email,
        String password
) {}
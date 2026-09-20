package com.monitorx.authservice.dto;

public record UserContactResponse(Long userId, String email, boolean enabled) {}

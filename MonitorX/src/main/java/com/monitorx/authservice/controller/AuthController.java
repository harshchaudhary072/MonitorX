package com.monitorx.authservice.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.monitorx.authservice.dto.AuthResponse;
import com.monitorx.authservice.dto.LoginRequest;
import com.monitorx.authservice.dto.RegisterRequest;
import com.monitorx.authservice.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }
    
//    @GetMapping("/admin/test")
//    @PreAuthorize("hasRole('ADMIN')")
//    public String test() {
//        return "Admin access granted";
//    }
}
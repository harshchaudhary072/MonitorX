package com.monitorx.authservice.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.monitorx.authservice.dto.AuthResponse;
import com.monitorx.authservice.dto.LoginRequest;
import com.monitorx.authservice.dto.RegisterRequest;
import com.monitorx.authservice.entity.Role;
import com.monitorx.authservice.entity.RoleType;
import com.monitorx.authservice.entity.User;
import com.monitorx.authservice.repository.RoleRepository;
import com.monitorx.authservice.repository.UserRepository;
import com.monitorx.authservice.security.JwtService;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {

    	Set<Role> roles = request.roles().stream()
    	        .map(RoleType::valueOf)
    	        .map(roleRepository::findByName)
    	        .map(optional -> optional.orElseThrow())
    	        .collect(Collectors.toSet());

        User user = new User(
                request.email(),
                passwordEncoder.encode(request.password()),
                roles,
                true
        );

        userRepository.save(user);

        String token = jwtService.generateToken(user.getEmail());
        return new AuthResponse(token);
    }

    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.email())
                .orElseThrow();

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        String token = jwtService.generateToken(user.getEmail());
        return new AuthResponse(token);
    }
}
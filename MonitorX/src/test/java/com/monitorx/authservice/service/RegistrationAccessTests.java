package com.monitorx.authservice.service;

import com.monitorx.authservice.dto.RegisterRequest;
import com.monitorx.authservice.entity.*;
import com.monitorx.authservice.repository.*;
import com.monitorx.authservice.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrationAccessTests {
    @Mock private UserRepository users;
    @Mock private RoleRepository roles;
    @Mock private PasswordEncoder encoder;
    @Mock private JwtService jwt;
    private AuthService service;

    @BeforeEach
    void setUp() {
        service = new AuthService(users, roles, encoder, jwt);
        when(roles.findByName(RoleType.USER)).thenReturn(Optional.of(new Role(RoleType.USER)));
        when(encoder.encode("password")).thenReturn("hashed-password");
        when(jwt.generateToken(any())).thenReturn("token");
    }

    private void registerAndVerify(Set<String> requestedRoles) {
        service.register(new RegisterRequest("new@example.test", "password", requestedRoles));
        var saved = ArgumentCaptor.forClass(User.class);
        verify(users).save(saved.capture());
        assertThat(saved.getValue().getRoles()).extracting(Role::getName).containsExactly(RoleType.USER);
        assertThat(saved.getValue().getPassword()).isEqualTo("hashed-password");
        verify(jwt).generateToken(saved.getValue());
        verify(roles).findByName(RoleType.USER);
        verifyNoMoreInteractions(roles);
    }

    @Test void privilegedRolesCannotBeSelfAssigned() { registerAndVerify(Set.of("ADMIN", "SUPPORT")); }
    @Test void omittedRolesDefaultToUser() { registerAndVerify(null); }
    @Test void emptyRolesDefaultToUser() { registerAndVerify(Set.of()); }
    @Test void normalRegistrationRemainsUser() { registerAndVerify(Set.of("USER")); }
}

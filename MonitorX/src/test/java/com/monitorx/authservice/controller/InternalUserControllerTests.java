package com.monitorx.authservice.controller;

import com.monitorx.authservice.entity.User;
import com.monitorx.authservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class InternalUserControllerTests {
    @Test
    void returnsContactOnlyForMatchingServiceToken() {
        UserRepository users = mock(UserRepository.class);
        var user = new User("recipient@example.test", "hash", Set.of(), true);
        org.springframework.test.util.ReflectionTestUtils.setField(user, "id", 10L);
        when(users.findById(10L)).thenReturn(Optional.of(user));
        var controller = new InternalUserController(users, "private-token");

        assertThat(controller.getContact(10L, "private-token").email()).isEqualTo("recipient@example.test");
        assertThatThrownBy(() -> controller.getContact(10L, "wrong"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode.value").isEqualTo(401);
    }
}

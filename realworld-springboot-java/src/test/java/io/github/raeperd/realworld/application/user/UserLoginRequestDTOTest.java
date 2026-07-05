package io.github.raeperd.realworld.application.user;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserLoginRequestDTOTest {

    @Test
    void when_create_dto_expect_getEmail_returns_email() {
        final var dto = new UserLoginRequestDTO("user@email.com", "password");

        assertThat(dto.getEmail()).isEqualTo("user@email.com");
    }

    @Test
    void when_create_dto_expect_getPassword_returns_password() {
        final var dto = new UserLoginRequestDTO("user@email.com", "my-password");

        assertThat(dto.getPassword()).isEqualTo("my-password");
    }

    @Test
    void when_create_two_dtos_with_same_values_expect_equal() {
        final var dto1 = new UserLoginRequestDTO("user@email.com", "password");
        final var dto2 = new UserLoginRequestDTO("user@email.com", "password");

        assertThat(dto1).isEqualTo(dto2);
    }
}

package io.github.raeperd.realworld.application.user;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserPostRequestDTOTest {

    @Test
    void when_create_dto_expect_getEmail_returns_email() {
        final var dto = new UserPostRequestDTO("user@email.com", "username", "password");

        assertThat(dto.getEmail()).isEqualTo("user@email.com");
    }

    @Test
    void when_create_dto_expect_getUsername_returns_username() {
        final var dto = new UserPostRequestDTO("user@email.com", "my-username", "password");

        assertThat(dto.getUsername()).isEqualTo("my-username");
    }

    @Test
    void when_create_dto_expect_getPassword_returns_password() {
        final var dto = new UserPostRequestDTO("user@email.com", "username", "my-password");

        assertThat(dto.getPassword()).isEqualTo("my-password");
    }

    @Test
    void when_toSignUpRequest_expect_email_mapped() {
        final var dto = new UserPostRequestDTO("user@email.com", "username", "password");

        final var request = dto.toSignUpRequest();

        assertThat(request.getEmail()).hasToString("user@email.com");
    }

    @Test
    void when_toSignUpRequest_expect_username_mapped() {
        final var dto = new UserPostRequestDTO("user@email.com", "my-username", "password");

        final var request = dto.toSignUpRequest();

        assertThat(request.getUserName()).hasToString("my-username");
    }

    @Test
    void when_toSignUpRequest_expect_raw_password_mapped() {
        final var dto = new UserPostRequestDTO("user@email.com", "username", "raw-password");

        final var request = dto.toSignUpRequest();

        assertThat(request.getRawPassword()).isEqualTo("raw-password");
    }
}

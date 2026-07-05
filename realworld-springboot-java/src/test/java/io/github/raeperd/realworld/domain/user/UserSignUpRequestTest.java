package io.github.raeperd.realworld.domain.user;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserSignUpRequestTest {

    @Test
    void when_create_request_expect_getEmail_returns_email() {
        final var email = new Email("user@email.com");
        final var request = new UserSignUpRequest(email, new UserName("name"), "password");

        assertThat(request.getEmail()).isEqualTo(email);
    }

    @Test
    void when_create_request_expect_getUserName_returns_userName() {
        final var userName = new UserName("name");
        final var request = new UserSignUpRequest(new Email("user@email.com"), userName, "password");

        assertThat(request.getUserName()).isEqualTo(userName);
    }

    @Test
    void when_create_request_expect_getRawPassword_returns_password() {
        final var request = new UserSignUpRequest(new Email("user@email.com"), new UserName("name"), "raw-password");

        assertThat(request.getRawPassword()).isEqualTo("raw-password");
    }
}

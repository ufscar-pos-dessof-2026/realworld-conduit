package io.github.raeperd.realworld.application.user;

import org.junit.jupiter.api.Test;

import static io.github.raeperd.realworld.domain.user.UserTestUtils.userWithEmailAndName;
import static org.assertj.core.api.Assertions.assertThat;

class UserModelTest {

    @Test
    void when_fromUserAndToken_expect_email_mapped() {
        final var user = userWithEmailAndName("user@email.com", "username");

        final var model = UserModel.fromUserAndToken(user, "token");

        assertThat(model.getEmail()).isEqualTo("user@email.com");
    }

    @Test
    void when_fromUserAndToken_expect_username_mapped() {
        final var user = userWithEmailAndName("user@email.com", "username");

        final var model = UserModel.fromUserAndToken(user, "token");

        assertThat(model.getUsername()).isEqualTo("username");
    }

    @Test
    void when_fromUserAndToken_expect_token_mapped() {
        final var user = userWithEmailAndName("user@email.com", "username");

        final var model = UserModel.fromUserAndToken(user, "my-jwt-token");

        assertThat(model.getToken()).isEqualTo("my-jwt-token");
    }

    @Test
    void when_fromUserAndToken_with_null_bio_expect_bio_null() {
        final var user = userWithEmailAndName("user@email.com", "username");

        final var model = UserModel.fromUserAndToken(user, "token");

        assertThat(model.getBio()).isNull();
    }

    @Test
    void when_fromUserAndToken_with_null_image_expect_image_as_null_string() {
        final var user = userWithEmailAndName("user@email.com", "username");

        final var model = UserModel.fromUserAndToken(user, "token");

        assertThat(model.getImage()).isEqualTo("null");
    }
}

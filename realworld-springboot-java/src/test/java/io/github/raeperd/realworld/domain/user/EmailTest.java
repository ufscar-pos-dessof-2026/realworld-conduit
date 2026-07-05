package io.github.raeperd.realworld.domain.user;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EmailTest {

    @Test
    void when_same_address_expect_equal_and_hashCode() {
        final var email = new Email("user@email.com");
        final var sameEmail = new Email("user@email.com");

        assertThat(email)
                .isEqualTo(sameEmail)
                .hasSameHashCodeAs(sameEmail);
    }

    @Test
    void when_email_created_expect_toString_with_address() {
        final var email = new Email("user@email.com");

        assertThat(email).hasToString("user@email.com");
    }

    @Test
    void when_compare_email_with_null_expect_not_equal() {
        final var email = new Email("user@email.com");

        assertThat(email).isNotEqualTo(null);
    }

    @Test
    void when_compare_email_with_different_type_expect_not_equal() {
        final var email = new Email("user@email.com");

        assertThat(email).isNotEqualTo("user@email.com");
    }

    @Test
    void when_compare_email_with_itself_expect_equal() {
        final var email = new Email("user@email.com");

        assertThat(email).isEqualTo(email);
    }

}
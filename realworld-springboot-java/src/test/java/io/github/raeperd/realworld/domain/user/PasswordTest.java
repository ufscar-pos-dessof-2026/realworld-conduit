package io.github.raeperd.realworld.domain.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PasswordTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    void when_create_password_expect_passwordEncoder_encode() {
        Password.of("raw-password", passwordEncoder);

        verify(passwordEncoder, times(1)).encode("raw-password");
    }

    @Test
    void when_matches_password_expect_passwordEncoder_matches() {
        given(passwordEncoder.encode("raw-password")).willReturn("encoded-password");

        final var password = Password.of("raw-password", passwordEncoder);
        password.matchesPassword("raw-password", passwordEncoder);

        then(passwordEncoder).should(times(1)).matches("raw-password", "encoded-password");
    }

    @Test
    void when_matches_password_with_correct_password_expect_returns_true() {
        given(passwordEncoder.encode("raw-password")).willReturn("encoded-password");
        given(passwordEncoder.matches("raw-password", "encoded-password")).willReturn(true);

        final var password = Password.of("raw-password", passwordEncoder);
        final var result = password.matchesPassword("raw-password", passwordEncoder);

        assertThat(result).isTrue();
    }

    @Test
    void when_matches_password_with_wrong_password_expect_returns_false() {
        given(passwordEncoder.encode("raw-password")).willReturn("encoded-password");
        given(passwordEncoder.matches("wrong-password", "encoded-password")).willReturn(false);

        final var password = Password.of("raw-password", passwordEncoder);
        final var result = password.matchesPassword("wrong-password", passwordEncoder);

        assertThat(result).isFalse();
    }

}
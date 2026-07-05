package io.github.raeperd.realworld.domain.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {

    private static final PasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    @Autowired
    private UserRepository userRepository;

    @Test
    void when_save_user_expect_saved() {
        var userToSave = User.of(new Email("user@email.com"),
                new UserName("name"),
                Password.of("rawPassword", PASSWORD_ENCODER));

        assertThat(userRepository.save(userToSave)).hasNoNullFieldsOrProperties();
    }

    @Test
    void when_save_user_with_image_expect_saved() {
        var userToSave = User.of(new Email("user@email.com"),
                new UserName("name"),
                Password.of("rawPassword", PASSWORD_ENCODER));
        var imageToSave = new Image("some-image");

        userToSave.changeImage(imageToSave);

        assertThat(userRepository.save(userToSave))
                .extracting(User::getImage)
                .isEqualTo(imageToSave);
    }

    @Test
    void when_findById_with_existing_id_expect_user_found() {
        assertThat(userRepository.findById(1L)).isPresent();
    }

    @Test
    void when_findById_with_nonexistent_id_expect_empty() {
        assertThat(userRepository.findById(9999L)).isEmpty();
    }

    @Test
    void when_findFirstByEmail_with_existing_email_expect_user_found() {
        assertThat(userRepository.findFirstByEmail(new Email("databaseUser@email.com"))).isPresent();
    }

    @Test
    void when_findFirstByEmail_with_nonexistent_email_expect_empty() {
        assertThat(userRepository.findFirstByEmail(new Email("nonexistent@email.com"))).isEmpty();
    }

    @Test
    void when_findFirstByProfileUserName_with_existing_name_expect_user_found() {
        assertThat(userRepository.findFirstByProfileUserName(new UserName("databaseUser"))).isPresent();
    }

    @Test
    void when_findFirstByProfileUserName_with_nonexistent_name_expect_empty() {
        assertThat(userRepository.findFirstByProfileUserName(new UserName("nonexistent"))).isEmpty();
    }

}
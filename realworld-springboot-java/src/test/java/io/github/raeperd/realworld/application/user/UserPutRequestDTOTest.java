package io.github.raeperd.realworld.application.user;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserPutRequestDTOTest {

    @Test
    void when_toUpdateRequest_with_all_fields_expect_all_present() {
        final var dto = new UserPutRequestDTO("user@email.com", "username", "password", "bio", "image");

        final var request = dto.toUpdateRequest();

        assertThat(request.getEmailToUpdate()).isPresent();
        assertThat(request.getUserNameToUpdate()).isPresent();
        assertThat(request.getPasswordToUpdate()).contains("password");
        assertThat(request.getBioToUpdate()).contains("bio");
        assertThat(request.getImageToUpdate()).isPresent();
    }

    @Test
    void when_toUpdateRequest_with_null_email_expect_email_empty() {
        final var dto = new UserPutRequestDTO(null, "username", "password", "bio", "image");

        final var request = dto.toUpdateRequest();

        assertThat(request.getEmailToUpdate()).isEmpty();
    }

    @Test
    void when_toUpdateRequest_with_null_username_expect_username_empty() {
        final var dto = new UserPutRequestDTO("user@email.com", null, "password", "bio", "image");

        final var request = dto.toUpdateRequest();

        assertThat(request.getUserNameToUpdate()).isEmpty();
    }

    @Test
    void when_toUpdateRequest_with_null_image_expect_image_empty() {
        final var dto = new UserPutRequestDTO("user@email.com", "username", "password", "bio", null);

        final var request = dto.toUpdateRequest();

        assertThat(request.getImageToUpdate()).isEmpty();
    }

    @Test
    void when_toUpdateRequest_with_all_null_expect_all_empty() {
        final var dto = new UserPutRequestDTO(null, null, null, null, null);

        final var request = dto.toUpdateRequest();

        assertThat(request.getEmailToUpdate()).isEmpty();
        assertThat(request.getUserNameToUpdate()).isEmpty();
        assertThat(request.getPasswordToUpdate()).isEmpty();
        assertThat(request.getBioToUpdate()).isEmpty();
        assertThat(request.getImageToUpdate()).isEmpty();
    }

    @Test
    void when_create_dto_expect_getters_return_values() {
        final var dto = new UserPutRequestDTO("user@email.com", "username", "password", "bio", "image");

        assertThat(dto.getEmail()).isEqualTo("user@email.com");
        assertThat(dto.getUsername()).isEqualTo("username");
        assertThat(dto.getPassword()).isEqualTo("password");
        assertThat(dto.getBio()).isEqualTo("bio");
        assertThat(dto.getImage()).isEqualTo("image");
    }
}

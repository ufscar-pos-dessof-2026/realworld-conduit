package io.github.raeperd.realworld.application.user;

import io.github.raeperd.realworld.domain.user.Image;
import io.github.raeperd.realworld.domain.user.UserName;
import org.junit.jupiter.api.Test;

import static io.github.raeperd.realworld.domain.user.ProfileTestUtils.profileOf;
import static org.assertj.core.api.Assertions.assertThat;

class ProfileModelTest {

    @Test
    void when_fromProfile_expect_username_mapped() {
        final var profile = profileOf(new UserName("test-user"), "bio", new Image("image"), false);

        final var model = ProfileModel.fromProfile(profile);

        assertThat(model.getProfile().getUsername()).isEqualTo("test-user");
    }

    @Test
    void when_fromProfile_expect_bio_mapped() {
        final var profile = profileOf(new UserName("user"), "my-bio", new Image("image"), false);

        final var model = ProfileModel.fromProfile(profile);

        assertThat(model.getProfile().getBio()).isEqualTo("my-bio");
    }

    @Test
    void when_fromProfile_expect_image_mapped() {
        final var profile = profileOf(new UserName("user"), "bio", new Image("image-url"), false);

        final var model = ProfileModel.fromProfile(profile);

        assertThat(model.getProfile().getImage()).isEqualTo("image-url");
    }

    @Test
    void when_fromProfile_with_following_true_expect_following_true() {
        final var profile = profileOf(new UserName("user"), "bio", new Image("image"), true);

        final var model = ProfileModel.fromProfile(profile);

        assertThat(model.getProfile().isFollowing()).isTrue();
    }

    @Test
    void when_fromProfile_with_following_false_expect_following_false() {
        final var profile = profileOf(new UserName("user"), "bio", new Image("image"), false);

        final var model = ProfileModel.fromProfile(profile);

        assertThat(model.getProfile().isFollowing()).isFalse();
    }

    @Test
    void when_fromProfile_expect_getProfile_not_null() {
        final var profile = profileOf(new UserName("user"), "bio", new Image("image"), false);

        final var model = ProfileModel.fromProfile(profile);

        assertThat(model.getProfile()).isNotNull();
    }
}

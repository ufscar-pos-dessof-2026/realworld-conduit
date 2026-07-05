package io.github.raeperd.realworld.domain.user;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ProfileTest {

    @Test
    void when_create_profile_expect_getUserName_returns_userName() {
        final var userName = new UserName("name");
        final var profile = new Profile(userName);

        assertThat(profile.getUserName()).isEqualTo(userName);
    }

    @Test
    void when_create_profile_expect_getBio_returns_null() {
        final var profile = new Profile(new UserName("name"));

        assertThat(profile.getBio()).isNull();
    }

    @Test
    void when_create_profile_expect_getImage_returns_null() {
        final var profile = new Profile(new UserName("name"));

        assertThat(profile.getImage()).isNull();
    }

    @Test
    void when_create_profile_expect_isFollowing_returns_false() {
        final var profile = new Profile(new UserName("name"));

        assertThat(profile.isFollowing()).isFalse();
    }

    @Test
    void when_withFollowing_true_expect_isFollowing_returns_true() {
        final var profile = new Profile(new UserName("name"));

        profile.withFollowing(true);

        assertThat(profile.isFollowing()).isTrue();
    }

    @Test
    void when_withFollowing_false_expect_isFollowing_returns_false() {
        final var profile = new Profile(new UserName("name"));
        profile.withFollowing(true);

        profile.withFollowing(false);

        assertThat(profile.isFollowing()).isFalse();
    }

    @Test
    void when_changeUserName_expect_getUserName_returns_new_name() {
        final var profile = new Profile(new UserName("name"));
        final var newName = new UserName("new-name");

        profile.changeUserName(newName);

        assertThat(profile.getUserName()).isEqualTo(newName);
    }

    @Test
    void when_changeBio_expect_getBio_returns_new_bio() {
        final var profile = new Profile(new UserName("name"));

        profile.changeBio("new bio");

        assertThat(profile.getBio()).isEqualTo("new bio");
    }

    @Test
    void when_changeImage_expect_getImage_returns_new_image() {
        final var profile = new Profile(new UserName("name"));
        final var newImage = new Image("image-url");

        profile.changeImage(newImage);

        assertThat(profile.getImage()).isEqualTo(newImage);
    }
}

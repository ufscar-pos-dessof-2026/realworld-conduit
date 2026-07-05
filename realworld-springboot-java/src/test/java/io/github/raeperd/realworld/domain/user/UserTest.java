package io.github.raeperd.realworld.domain.user;

import io.github.raeperd.realworld.domain.article.Article;
import io.github.raeperd.realworld.domain.article.ArticleContents;
import io.github.raeperd.realworld.domain.article.ArticleUpdateRequest;
import io.github.raeperd.realworld.domain.article.comment.Comment;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class UserTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private Email emailMock;
    @Mock
    private UserName userNameMock;
    @Mock
    private Password passwordMock;

    @Test
    void when_create_user_getImage_return_null() {
        final var user = User.of(emailMock, userNameMock, passwordMock);

        assertThat(user.getImage()).isNull();
    }

    @Test
    void when_create_user_getBio_return_null() {
        final var user = User.of(emailMock, userNameMock, passwordMock);

        assertThat(user.getBio()).isNull();
    }

    @Test
    void when_user_have_different_email_expect_not_equal_and_hashCode(
            @Mock Email otherEmail, @Mock UserName otherName, @Mock Password otherPassword) {
        final var user = User.of(emailMock, userNameMock, passwordMock);
        final var userWithSameEmail = User.of(otherEmail, otherName, otherPassword);

        assertThat(userWithSameEmail)
                .isNotEqualTo(user)
                .extracting(User::hashCode)
                .isNotEqualTo(user.hashCode());
    }

    @Test
    void when_user_have_same_email_expect_equal_and_hashCode(@Mock UserName otherName, @Mock Password otherPassword) {
        final var user = User.of(emailMock, userNameMock, passwordMock);
        final var userWithSameEmail = User.of(emailMock, otherName, otherPassword);

        assertThat(userWithSameEmail)
                .isEqualTo(user)
                .hasSameHashCodeAs(user);
    }

    @Test
    void when_view_profile_not_following_user_expect_following_false(@Mock Email otherEmail) {
        final var user = User.of(emailMock, userNameMock, passwordMock);
        final var otherUser = User.of(otherEmail, userNameMock, passwordMock);

        assertThat(user.viewProfile(otherUser))
                .hasFieldOrPropertyWithValue("following", false);
    }

    @Test
    void when_matches_password_expect_password_matches_password() {
        final var user = User.of(emailMock, userNameMock, passwordMock);

        user.matchesPassword("some-password", passwordEncoder);

        verify(passwordMock, times(1)).matchesPassword("some-password", passwordEncoder);
    }

    @Test
    void when_changeEmail_expect_getEmail_return_new_email(@Mock Email emailToChange) {
        final var user = User.of(emailMock, userNameMock, passwordMock);

        user.changeEmail(emailToChange);

        assertThat(user.getEmail()).isEqualTo(emailToChange);
    }

    @Test
    void when_changePassword_expect_matchesPassword_matches_new_password(@Mock Password passwordToChange) {
        final var user = User.of(emailMock, userNameMock, passwordMock);

        user.changePassword(passwordToChange);

        user.matchesPassword("some-password", passwordEncoder);
        verify(passwordToChange, times(1)).matchesPassword("some-password", passwordEncoder);
    }

    @Test
    void when_changeName_expect_getName_return_new_name(@Mock UserName userNameToChange) {
        final var user = User.of(emailMock, userNameMock, passwordMock);

        user.changeName(userNameToChange);

        assertThat(user.getName()).isEqualTo(userNameToChange);
    }

    @Test
    void when_changeBio_expect_getBio_return_new_bio() {
        final var user = User.of(emailMock, userNameMock, passwordMock);

        user.changeBio("new bio");

        assertThat(user.getBio()).isEqualTo("new bio");
    }

    @Test
    void when_changeImage_expect_getImage_return_new_image(@Mock Image imageToChange) {
        final var user = User.of(emailMock, userNameMock, passwordMock);

        user.changeImage(imageToChange);

        assertThat(user.getImage()).isEqualTo(imageToChange);
    }

    @Test
    void when_compare_user_with_null_expect_not_equal() {
        final var user = User.of(emailMock, userNameMock, passwordMock);

        assertThat(user).isNotEqualTo(null);
    }

    @Test
    void when_compare_user_with_different_type_expect_not_equal() {
        final var user = User.of(emailMock, userNameMock, passwordMock);

        assertThat(user).isNotEqualTo("some-string");
    }

    @Test
    void when_compare_user_with_itself_expect_equal() {
        final var user = User.of(emailMock, userNameMock, passwordMock);

        assertThat(user).isEqualTo(user);
    }

    @Test
    void when_create_user_expect_getProfile_not_null() {
        final var user = User.of(emailMock, userNameMock, passwordMock);

        assertThat(user.getProfile()).isNotNull();
    }

    @Test
    void when_create_user_expect_getEmail_returns_email() {
        final var user = User.of(emailMock, userNameMock, passwordMock);

        assertThat(user.getEmail()).isEqualTo(emailMock);
    }

    @Test
    void when_create_user_expect_getName_returns_name() {
        final var user = User.of(emailMock, userNameMock, passwordMock);

        assertThat(user.getName()).isEqualTo(userNameMock);
    }

    @Test
    void when_writeArticle_expect_article_with_user_as_author(@Mock ArticleContents contents) {
        final var user = User.of(emailMock, userNameMock, passwordMock);

        final var article = user.writeArticle(contents);

        assertThat(article.getAuthor()).isEqualTo(user);
    }

    @Test
    void when_updateArticle_by_authorized_user_expect_no_exception(@Mock ArticleContents contents) {
        final var user = User.of(emailMock, userNameMock, passwordMock);
        final var article = user.writeArticle(contents);
        final var request = ArticleUpdateRequest.builder().build();

        user.updateArticle(article, request);
    }

    @Test
    void when_updateArticle_by_unauthorized_user_expect_IllegalAccessError(@Mock Email otherEmail, @Mock ArticleContents contents) {
        final var user = User.of(emailMock, userNameMock, passwordMock);
        final var otherUser = User.of(otherEmail, userNameMock, passwordMock);
        final var article = otherUser.writeArticle(contents);
        final var request = ArticleUpdateRequest.builder().build();

        assertThatThrownBy(() -> user.updateArticle(article, request))
                .isInstanceOf(IllegalAccessError.class);
    }

    @Test
    void when_writeCommentToArticle_expect_article_addComment_called(@Mock Article article) {
        final var user = User.of(emailMock, userNameMock, passwordMock);

        user.writeCommentToArticle(article, "body");

        then(article).should(times(1)).addComment(user, "body");
    }

    @Test
    void when_favoriteArticle_expect_article_afterUserFavoritesArticle_called(@Mock Article article) {
        final var user = User.of(emailMock, userNameMock, passwordMock);
        given(article.afterUserFavoritesArticle(user)).willReturn(article);

        user.favoriteArticle(article);

        then(article).should(times(1)).afterUserFavoritesArticle(user);
    }

    @Test
    void when_unfavoriteArticle_expect_article_afterUserUnFavoritesArticle_called(@Mock Article article) {
        final var user = User.of(emailMock, userNameMock, passwordMock);
        given(article.afterUserUnFavoritesArticle(user)).willReturn(article);

        user.unfavoriteArticle(article);

        then(article).should(times(1)).afterUserUnFavoritesArticle(user);
    }

    @Test
    void when_deleteArticleComment_expect_article_removeCommentByUser_called(@Mock Article article) {
        final var user = User.of(emailMock, userNameMock, passwordMock);

        user.deleteArticleComment(article, 1L);

        then(article).should(times(1)).removeCommentByUser(user, 1L);
    }

    @Test
    void when_viewArticleComments_with_empty_article_expect_empty_set(@Mock Article article) {
        final var user = User.of(emailMock, userNameMock, passwordMock);
        given(article.getComments()).willReturn(Set.of());

        final var result = user.viewArticleComments(article);

        assertThat(result).isEmpty();
    }

    @Test
    void when_viewArticleComments_with_comment_expect_comment_returned(
            @Mock Article article, @Mock Comment comment, @Mock Email commentAuthorEmail) {
        final var user = User.of(emailMock, userNameMock, passwordMock);
        final var commentAuthor = User.of(commentAuthorEmail, userNameMock, passwordMock);
        given(article.getComments()).willReturn(Set.of(comment));
        given(comment.getAuthor()).willReturn(commentAuthor);

        final var result = user.viewArticleComments(article);

        assertThat(result).contains(comment);
    }

    @Test
    void when_viewComment_expect_comment_returned(@Mock Comment comment, @Mock Email commentAuthorEmail) {
        final var user = User.of(emailMock, userNameMock, passwordMock);
        final var commentAuthor = User.of(commentAuthorEmail, userNameMock, passwordMock);
        given(comment.getAuthor()).willReturn(commentAuthor);

        final var result = user.viewComment(comment);

        assertThat(result).isEqualTo(comment);
    }

    @Test
    void when_view_profile_after_follow_expect_following_true(@Mock Email followeeEmail) {
        final var user = User.of(emailMock, userNameMock, passwordMock);
        final var followee = User.of(followeeEmail, userNameMock, passwordMock);

        user.followUser(followee);

        assertThat(user.viewProfile(followee).isFollowing()).isTrue();
    }

    @Test
    void when_view_profile_after_unfollow_expect_following_false(@Mock Email followeeEmail) {
        final var user = User.of(emailMock, userNameMock, passwordMock);
        final var followee = User.of(followeeEmail, userNameMock, passwordMock);

        user.followUser(followee);
        user.unfollowUser(followee);

        assertThat(user.viewProfile(followee).isFollowing()).isFalse();
    }
}
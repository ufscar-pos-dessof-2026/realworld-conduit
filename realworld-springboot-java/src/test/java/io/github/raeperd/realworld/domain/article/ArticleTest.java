package io.github.raeperd.realworld.domain.article;

import io.github.raeperd.realworld.domain.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArticleTest {

    @Mock
    private ArticleContents contents;
    @Mock
    private ArticleTitle title;
    @Mock
    private User author;

    @Test
    void when_article_has_different_author_expect_not_equal_and_hashCode(@Mock User otherUser) {
        when(contents.getTitle()).thenReturn(title);

        var article = new Article(author, contents);
        var articleFromOtherUser = new Article(otherUser, contents);

        assertThat(articleFromOtherUser)
                .isNotEqualTo(article)
                .extracting(Article::hashCode)
                .isNotEqualTo(article.hashCode());
    }

    @Test
    void when_article_has_different_contents_expect_not_equal_and_hashCode(@Mock ArticleContents otherContents, @Mock ArticleTitle otherTitle) {
        when(contents.getTitle()).thenReturn(title);
        when(otherContents.getTitle()).thenReturn(otherTitle);

        var article = new Article(author, contents);
        var articleWithOtherContents = new Article(author, otherContents);

        assertThat(articleWithOtherContents)
                .isNotEqualTo(article)
                .extracting(Article::hashCode)
                .isNotEqualTo(article.hashCode());
    }

    @Test
    void when_article_has_same_author_and_title_expect_equal_and_hashCode() {
        when(contents.getTitle()).thenReturn(title);

        var article = new Article(author, contents);
        var articleWithSameAuthorSlug = new Article(author, contents);

        assertThat(articleWithSameAuthorSlug)
                .isEqualTo(article)
                .hasSameHashCodeAs(article);
    }

    @Test
    void when_compare_article_with_null_expect_not_equal() {
        assertThat(new Article(author, contents)).isNotEqualTo(null);
    }

    @Test
    void when_compare_article_with_different_type_expect_not_equal() {
        assertThat(new Article(author, contents)).isNotEqualTo("some string");
    }

    @Test
    void when_compare_article_with_itself_expect_equal() {
        var article = new Article(author, contents);
        assertThat(article).isEqualTo(article);
    }

    @Test
    void when_afterUserFavoritesArticle_expect_favorited_and_count_one(@Mock User user) {
        var article = new Article(author, contents);
        article.afterUserFavoritesArticle(user);
        assertThat(article.isFavorited()).isTrue();
        assertThat(article.getFavoritedCount()).isEqualTo(1);
    }

    @Test
    void when_afterUserUnFavoritesArticle_after_favoriting_expect_not_favorited(@Mock User user) {
        var article = new Article(author, contents);
        article.afterUserFavoritesArticle(user);
        article.afterUserUnFavoritesArticle(user);
        assertThat(article.isFavorited()).isFalse();
        assertThat(article.getFavoritedCount()).isEqualTo(0);
    }

    @Test
    void when_addComment_expect_comment_added_to_article(@Mock User commentAuthor) {
        var article = new Article(author, contents);
        var comment = article.addComment(commentAuthor, "comment body");
        assertThat(article.getComments()).contains(comment);
        assertThat(comment.getBody()).isEqualTo("comment body");
    }

    @Test
    void when_removeCommentByUser_with_nonexistent_id_expect_NoSuchElementException() {
        var article = new Article(author, contents);
        assertThatThrownBy(() -> article.removeCommentByUser(author, 999L))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void when_removeCommentByUser_by_unauthorized_user_expect_IllegalAccessError(@Mock User otherUser) {
        var article = new Article(author, contents);
        var comment = article.addComment(author, "body");
        ReflectionTestUtils.setField(comment, "id", 1L);
        assertThatThrownBy(() -> article.removeCommentByUser(otherUser, 1L))
                .isInstanceOf(IllegalAccessError.class);
    }

    @Test
    void when_removeCommentByUser_by_authorized_user_expect_comment_removed() {
        var article = new Article(author, contents);
        var comment = article.addComment(author, "body");
        ReflectionTestUtils.setField(comment, "id", 1L);
        article.removeCommentByUser(author, 1L);
        assertThat(article.getComments()).doesNotContain(comment);
    }
}
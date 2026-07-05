package io.github.raeperd.realworld.application.article;

import io.github.raeperd.realworld.domain.article.Article;
import io.github.raeperd.realworld.domain.article.ArticleContents;
import io.github.raeperd.realworld.domain.article.ArticleTitle;
import io.github.raeperd.realworld.domain.article.tag.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Set;

import static io.github.raeperd.realworld.domain.user.UserTestUtils.userWithEmailAndName;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArticleModelTest {

    @Test
    void when_fromArticle_expect_nested_fields_match_article() {
        var article = sampleArticle();

        var model = ArticleModel.fromArticle(article);

        assertThat(model.getArticle()).isNotNull();
        assertThat(model.getArticle().getSlug()).isEqualTo("some-slug");
        assertThat(model.getArticle().getTitle()).isEqualTo("Some Title");
        assertThat(model.getArticle().getDescription()).isEqualTo("description");
        assertThat(model.getArticle().getBody()).isEqualTo("body");
        assertThat(model.getArticle().getTagList()).containsExactly("java");
        assertThat(model.getArticle().isFavorited()).isFalse();
        assertThat(model.getArticle().getFavoritesCount()).isEqualTo(0);
    }

    @Test
    void when_fromArticle_expect_author_and_timestamps_present() {
        var article = sampleArticle();

        var model = ArticleModel.fromArticle(article);

        assertThat(model.getArticle().getCreatedAt()).isNotNull();
        assertThat(model.getArticle().getUpdatedAt()).isNotNull();
        assertThat(model.getArticle().getAuthor()).isNotNull();
        assertThat(model.getArticle().getAuthor().getUsername()).isEqualTo("author");
    }

    @Test
    void when_fromArticle_favorited_true_expect_model_favorited() {
        var article = sampleArticle();
        when(article.isFavorited()).thenReturn(true);
        when(article.getFavoritedCount()).thenReturn(3);

        var model = ArticleModel.fromArticle(article);

        assertThat(model.getArticle().isFavorited()).isTrue();
        assertThat(model.getArticle().getFavoritesCount()).isEqualTo(3);
    }

    private Article sampleArticle() {
        var article = mock(Article.class);
        var contents = mock(ArticleContents.class);
        var title = mock(ArticleTitle.class);
        when(title.getSlug()).thenReturn("some-slug");
        when(title.getTitle()).thenReturn("Some Title");
        when(contents.getTitle()).thenReturn(title);
        when(contents.getDescription()).thenReturn("description");
        when(contents.getBody()).thenReturn("body");
        when(contents.getTags()).thenReturn(Set.of(new Tag("java")));
        when(article.getContents()).thenReturn(contents);
        when(article.getCreatedAt()).thenReturn(Instant.now());
        when(article.getUpdatedAt()).thenReturn(Instant.now());
        when(article.isFavorited()).thenReturn(false);
        when(article.getFavoritedCount()).thenReturn(0);
        when(article.getAuthor()).thenReturn(userWithEmailAndName("author@email.com", "author"));
        return article;
    }
}

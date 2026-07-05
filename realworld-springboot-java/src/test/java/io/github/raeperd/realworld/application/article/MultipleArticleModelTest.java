package io.github.raeperd.realworld.application.article;

import io.github.raeperd.realworld.domain.article.Article;
import io.github.raeperd.realworld.domain.article.ArticleContents;
import io.github.raeperd.realworld.domain.article.ArticleTitle;
import io.github.raeperd.realworld.domain.article.tag.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import static io.github.raeperd.realworld.domain.user.UserTestUtils.userWithEmailAndName;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MultipleArticleModelTest {

    @Test
    void when_fromArticles_with_empty_page_expect_empty_model() {
        var model = MultipleArticleModel.fromArticles(Page.empty());

        assertThat(model.getArticles()).isEmpty();
        assertThat(model.getArticlesCount()).isEqualTo(0);
    }

    @Test
    void when_fromArticles_with_one_article_expect_count_one() {
        var articlePage = new PageImpl<>(List.of(sampleArticle()));

        var model = MultipleArticleModel.fromArticles(articlePage);

        assertThat(model.getArticles()).hasSize(1);
        assertThat(model.getArticlesCount()).isEqualTo(1);
    }

    @Test
    void when_fromArticles_with_two_articles_expect_count_two() {
        var articlePage = new PageImpl<>(List.of(sampleArticle(), sampleArticle()));

        var model = MultipleArticleModel.fromArticles(articlePage);

        assertThat(model.getArticles()).hasSize(2);
        assertThat(model.getArticlesCount()).isEqualTo(2);
    }

    @Test
    void when_fromArticles_expect_article_fields_mapped_correctly() {
        var articlePage = new PageImpl<>(List.of(sampleArticle()));

        var model = MultipleArticleModel.fromArticles(articlePage);

        var nestedArticle = model.getArticles().get(0);
        assertThat(nestedArticle.getSlug()).isEqualTo("some-slug");
        assertThat(nestedArticle.getTitle()).isEqualTo("Some Title");
        assertThat(nestedArticle.getTagList()).contains("java");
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

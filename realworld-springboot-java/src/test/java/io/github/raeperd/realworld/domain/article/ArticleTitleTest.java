package io.github.raeperd.realworld.domain.article;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ArticleTitleTest {

    @Test
    void when_create_with_title_expect_valid_slug() {
        var title = "\n\n Some?\t\n Title  .";
        var slugExpected = "some-title";

        var articleTitle = ArticleTitle.of(title);

        assertThat(articleTitle.getSlug()).isEqualTo(slugExpected);
    }

    @Test
    void when_articleTitle_has_different_slug_expect_not_equal_and_hashCode() {
        var articleTitle = ArticleTitle.of("some title");
        var articleTitleWithDifferentSlug = ArticleTitle.of("other Title");

        assertThat(articleTitleWithDifferentSlug)
                .isNotEqualTo(articleTitle)
                .extracting(ArticleTitle::hashCode)
                .isNotEqualTo(articleTitle.hashCode());
    }

    @Test
    void when_articleTitle_has_same_slug_expect_equal_and_hashCode() {
        var articleTitle = ArticleTitle.of("some title");
        var articleTitleWithSameSlug = ArticleTitle.of("Some Title");

        assertThat(articleTitleWithSameSlug)
                .isEqualTo(articleTitle)
                .hasSameHashCodeAs(articleTitle);
    }

    @Test
    void when_compare_articleTitle_with_null_expect_not_equal() {
        assertThat(ArticleTitle.of("some title")).isNotEqualTo(null);
    }

    @Test
    void when_compare_articleTitle_with_different_type_expect_not_equal() {
        assertThat(ArticleTitle.of("some title")).isNotEqualTo("some-title");
    }

    @Test
    void when_compare_articleTitle_with_itself_expect_equal() {
        var articleTitle = ArticleTitle.of("some title");
        assertThat(articleTitle).isEqualTo(articleTitle);
    }

    @Test
    void when_create_articleTitle_expect_getTitle_returns_original_title() {
        var articleTitle = ArticleTitle.of("My Title");
        assertThat(articleTitle.getTitle()).isEqualTo("My Title");
    }
}
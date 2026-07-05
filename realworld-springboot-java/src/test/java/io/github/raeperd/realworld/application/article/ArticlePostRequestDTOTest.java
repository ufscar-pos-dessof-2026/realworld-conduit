package io.github.raeperd.realworld.application.article;

import io.github.raeperd.realworld.domain.article.ArticleTitle;
import io.github.raeperd.realworld.domain.article.tag.Tag;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static java.util.Collections.emptySet;
import static org.assertj.core.api.Assertions.assertThat;

class ArticlePostRequestDTOTest {

    @Test
    void when_toArticleContents_expect_title_converted_to_slug() {
        var dto = new ArticlePostRequestDTO("Some Title", "description", "body", emptySet());

        var contents = dto.toArticleContents();

        assertThat(contents.getTitle()).isEqualTo(ArticleTitle.of("Some Title"));
        assertThat(contents.getTitle().getSlug()).isEqualTo("some-title");
    }

    @Test
    void when_toArticleContents_expect_description_and_body_preserved() {
        var dto = new ArticlePostRequestDTO("title", "my description", "my body", emptySet());

        var contents = dto.toArticleContents();

        assertThat(contents.getDescription()).isEqualTo("my description");
        assertThat(contents.getBody()).isEqualTo("my body");
    }

    @Test
    void when_toArticleContents_expect_tags_preserved() {
        var tag = new Tag("spring");
        var dto = new ArticlePostRequestDTO("title", "description", "body", Set.of(tag));

        var contents = dto.toArticleContents();

        assertThat(contents.getTags()).contains(tag);
    }

    @Test
    void when_toArticleContents_with_empty_tags_expect_empty_set() {
        var dto = new ArticlePostRequestDTO("title", "description", "body", emptySet());

        var contents = dto.toArticleContents();

        assertThat(contents.getTags()).isEmpty();
    }
}

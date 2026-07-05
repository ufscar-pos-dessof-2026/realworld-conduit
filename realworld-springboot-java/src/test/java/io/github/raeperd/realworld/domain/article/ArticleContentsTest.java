package io.github.raeperd.realworld.domain.article;

import io.github.raeperd.realworld.domain.article.tag.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;

import static io.github.raeperd.realworld.domain.article.ArticleUpdateRequest.builder;
import static java.util.Collections.emptySet;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class ArticleContentsTest {


    @Test
    void when_updateArticle_with_no_update_field_request_expect_not_changed() {
        final var articleContents = sampleArticleContents();
        final var emptyUpdateRequest = builder().build();

        articleContents.updateArticleContentsIfPresent(emptyUpdateRequest);

        assertThatEqualArticleContents(articleContents, sampleArticleContents());
    }

    @Test
    void when_updateArticle_with_all_field_expect_changed(@Mock ArticleTitle titleToUpdate) {
        final var articleContents = sampleArticleContents();
        final var fullUpdateRequest = builder().titleToUpdate(titleToUpdate)
                .descriptionToUpdate("descriptionToUpdate")
                .bodyToUpdate("bodyToUpdate")
                .build();

        articleContents.updateArticleContentsIfPresent(fullUpdateRequest);

        assertThat(articleContents.getTitle()).isEqualTo(titleToUpdate);
        assertThat(articleContents.getDescription()).isEqualTo("descriptionToUpdate");
        assertThat(articleContents.getBody()).isEqualTo("bodyToUpdate");
    }

    @Test
    void when_updateArticle_with_only_title_expect_title_changed_others_not(@Mock ArticleTitle titleToUpdate) {
        var articleContents = sampleArticleContents();
        var updateRequest = builder().titleToUpdate(titleToUpdate).build();

        articleContents.updateArticleContentsIfPresent(updateRequest);

        assertThat(articleContents.getTitle()).isEqualTo(titleToUpdate);
        assertThat(articleContents.getDescription()).isEqualTo("description");
        assertThat(articleContents.getBody()).isEqualTo("body");
    }

    @Test
    void when_updateArticle_with_only_description_expect_description_changed_others_not() {
        var articleContents = sampleArticleContents();
        var updateRequest = builder().descriptionToUpdate("new description").build();

        articleContents.updateArticleContentsIfPresent(updateRequest);

        assertThat(articleContents.getTitle()).isEqualTo(ArticleTitle.of("title"));
        assertThat(articleContents.getDescription()).isEqualTo("new description");
        assertThat(articleContents.getBody()).isEqualTo("body");
    }

    @Test
    void when_updateArticle_with_only_body_expect_body_changed_others_not() {
        var articleContents = sampleArticleContents();
        var updateRequest = builder().bodyToUpdate("new body").build();

        articleContents.updateArticleContentsIfPresent(updateRequest);

        assertThat(articleContents.getTitle()).isEqualTo(ArticleTitle.of("title"));
        assertThat(articleContents.getDescription()).isEqualTo("description");
        assertThat(articleContents.getBody()).isEqualTo("new body");
    }

    @Test
    void when_articleContents_created_expect_getters_return_values() {
        var contents = sampleArticleContents();
        assertThat(contents.getDescription()).isEqualTo("description");
        assertThat(contents.getBody()).isEqualTo("body");
        assertThat(contents.getTags()).isEmpty();
    }

    @Test
    void when_setTags_expect_tags_updated() {
        var contents = sampleArticleContents();
        var newTags = Set.of(new Tag("new-tag"));
        contents.setTags(newTags);
        assertThat(contents.getTags()).containsExactlyInAnyOrderElementsOf(newTags);
    }

    private ArticleContents sampleArticleContents() {
        return new ArticleContents("description", ArticleTitle.of("title"), "body", emptySet());
    }

    private void assertThatEqualArticleContents(ArticleContents left, ArticleContents right) {
        assertThat(equalsArticleContents(left, right)).isTrue();
    }

    private boolean equalsArticleContents(ArticleContents left, ArticleContents right) {
        if (!left.getTitle().equals(right.getTitle())) {
            return false;
        }
        if (!left.getDescription().equals(right.getDescription())) {
            return false;
        }
        if (!left.getBody().equals(right.getBody())) {
            return false;
        }
        return left.getTags().equals(right.getTags());
    }

}
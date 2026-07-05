package io.github.raeperd.realworld.application.tag;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class TagsModelTest {

    @Test
    void when_create_tagsModel_expect_getTags_returns_tags() {
        final var tags = Set.of("tag1", "tag2", "tag3");
        final var model = new TagsModel(tags);

        assertThat(model.getTags()).containsExactlyInAnyOrderElementsOf(tags);
    }

    @Test
    void when_create_tagsModel_with_empty_set_expect_getTags_returns_empty() {
        final var model = new TagsModel(Set.of());

        assertThat(model.getTags()).isEmpty();
    }

    @Test
    void when_create_tagsModel_with_single_tag_expect_one_element() {
        final var model = new TagsModel(Set.of("only-tag"));

        assertThat(model.getTags()).hasSize(1).contains("only-tag");
    }
}

package io.github.raeperd.realworld.application.article;

import io.github.raeperd.realworld.domain.article.ArticleTitle;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ArticlePutRequestDTOTest {

    @Test
    void when_toUpdateRequest_with_all_fields_expect_all_present() {
        var dto = new ArticlePutRequestDTO("New Title", "new description", "new body");

        var request = dto.toUpdateRequest();

        assertThat(request.getTitleToUpdate()).contains(ArticleTitle.of("New Title"));
        assertThat(request.getDescriptionToUpdate()).contains("new description");
        assertThat(request.getBodyToUpdate()).contains("new body");
    }

    @Test
    void when_toUpdateRequest_with_null_title_expect_title_empty() {
        var dto = new ArticlePutRequestDTO(null, "description", "body");

        var request = dto.toUpdateRequest();

        assertThat(request.getTitleToUpdate()).isEmpty();
        assertThat(request.getDescriptionToUpdate()).contains("description");
        assertThat(request.getBodyToUpdate()).contains("body");
    }

    @Test
    void when_toUpdateRequest_with_null_description_expect_description_empty() {
        var dto = new ArticlePutRequestDTO("title", null, "body");

        var request = dto.toUpdateRequest();

        assertThat(request.getTitleToUpdate()).contains(ArticleTitle.of("title"));
        assertThat(request.getDescriptionToUpdate()).isEmpty();
        assertThat(request.getBodyToUpdate()).contains("body");
    }

    @Test
    void when_toUpdateRequest_with_null_body_expect_body_empty() {
        var dto = new ArticlePutRequestDTO("title", "description", null);

        var request = dto.toUpdateRequest();

        assertThat(request.getTitleToUpdate()).contains(ArticleTitle.of("title"));
        assertThat(request.getDescriptionToUpdate()).contains("description");
        assertThat(request.getBodyToUpdate()).isEmpty();
    }

    @Test
    void when_toUpdateRequest_with_all_null_expect_all_empty() {
        var dto = new ArticlePutRequestDTO(null, null, null);

        var request = dto.toUpdateRequest();

        assertThat(request.getTitleToUpdate()).isEmpty();
        assertThat(request.getDescriptionToUpdate()).isEmpty();
        assertThat(request.getBodyToUpdate()).isEmpty();
    }
}

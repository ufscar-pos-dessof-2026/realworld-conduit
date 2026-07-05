package io.github.raeperd.realworld.domain.article;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static io.github.raeperd.realworld.domain.article.ArticleUpdateRequest.builder;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class ArticleUpdateRequestTest {

    @Test
    void when_articleUpdateRequest_created_without_field_expect_get_return_empty() {
        final var requestWithoutFields = builder().build();

        assertThat(requestWithoutFields.getTitleToUpdate()).isEmpty();
        assertThat(requestWithoutFields.getDescriptionToUpdate()).isEmpty();
        assertThat(requestWithoutFields.getBodyToUpdate()).isEmpty();
    }

    @Test
    void when_articleUpdateRequest_created_with_all_fields_expect_all_fields(@Mock ArticleTitle title) {
        final var requestWithAllFields = builder()
                .titleToUpdate(title)
                .descriptionToUpdate("descriptionToUpdate")
                .bodyToUpdate("bodyToUpdate")
                .build();

        assertThat(requestWithAllFields).hasNoNullFieldsOrProperties();
        assertThat(requestWithAllFields.getTitleToUpdate()).contains(title);
        assertThat(requestWithAllFields.getDescriptionToUpdate()).contains("descriptionToUpdate");
        assertThat(requestWithAllFields.getBodyToUpdate()).contains("bodyToUpdate");
    }

    @Test
    void when_articleUpdateRequest_created_with_only_title_expect_others_empty(@Mock ArticleTitle title) {
        var requestWithOnlyTitle = builder().titleToUpdate(title).build();
        assertThat(requestWithOnlyTitle.getTitleToUpdate()).contains(title);
        assertThat(requestWithOnlyTitle.getDescriptionToUpdate()).isEmpty();
        assertThat(requestWithOnlyTitle.getBodyToUpdate()).isEmpty();
    }

    @Test
    void when_articleUpdateRequest_created_with_only_description_expect_others_empty() {
        var requestWithOnlyDescription = builder().descriptionToUpdate("description").build();
        assertThat(requestWithOnlyDescription.getTitleToUpdate()).isEmpty();
        assertThat(requestWithOnlyDescription.getDescriptionToUpdate()).contains("description");
        assertThat(requestWithOnlyDescription.getBodyToUpdate()).isEmpty();
    }

    @Test
    void when_articleUpdateRequest_created_with_only_body_expect_others_empty() {
        var requestWithOnlyBody = builder().bodyToUpdate("body").build();
        assertThat(requestWithOnlyBody.getTitleToUpdate()).isEmpty();
        assertThat(requestWithOnlyBody.getDescriptionToUpdate()).isEmpty();
        assertThat(requestWithOnlyBody.getBodyToUpdate()).contains("body");
    }

}
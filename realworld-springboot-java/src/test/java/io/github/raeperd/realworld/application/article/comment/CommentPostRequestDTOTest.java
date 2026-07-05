package io.github.raeperd.realworld.application.article.comment;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CommentPostRequestDTOTest {

    @Test
    void when_create_dto_expect_getBody_returns_body() {
        var dto = new CommentPostRequestDTO("some body");

        assertThat(dto.getBody()).isEqualTo("some body");
    }

    @Test
    void when_create_dto_with_blank_body_expect_getBody_returns_blank() {
        var dto = new CommentPostRequestDTO("   ");

        assertThat(dto.getBody()).isEqualTo("   ");
    }

    @Test
    void when_create_two_dtos_with_same_body_expect_bodies_equal() {
        var dto1 = new CommentPostRequestDTO("body");
        var dto2 = new CommentPostRequestDTO("body");

        assertThat(dto1.getBody()).isEqualTo(dto2.getBody());
    }
}

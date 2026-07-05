package io.github.raeperd.realworld.application.article.comment;

import io.github.raeperd.realworld.domain.article.comment.Comment;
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
class MultipleCommentModelTest {

    @Test
    void when_fromComments_with_empty_set_expect_empty_list() {
        var model = MultipleCommentModel.fromComments(Set.of());

        assertThat(model.getComments()).isEmpty();
    }

    @Test
    void when_fromComments_with_one_comment_expect_one_in_list() {
        var model = MultipleCommentModel.fromComments(Set.of(sampleComment()));

        assertThat(model.getComments()).hasSize(1);
    }

    @Test
    void when_fromComments_expect_comment_fields_mapped_correctly() {
        var model = MultipleCommentModel.fromComments(Set.of(sampleComment()));

        var nested = model.getComments().get(0);
        assertThat(nested.getId()).isEqualTo(1L);
        assertThat(nested.getBody()).isEqualTo("comment body");
        assertThat(nested.getCreatedAt()).isNotNull();
        assertThat(nested.getUpdatedAt()).isNotNull();
        assertThat(nested.getAuthor()).isNotNull();
    }

    private Comment sampleComment() {
        var comment = mock(Comment.class);
        when(comment.getId()).thenReturn(1L);
        when(comment.getBody()).thenReturn("comment body");
        when(comment.getCreatedAt()).thenReturn(Instant.now());
        when(comment.getUpdatedAt()).thenReturn(Instant.now());
        when(comment.getAuthor()).thenReturn(userWithEmailAndName("author@email.com", "author"));
        return comment;
    }
}

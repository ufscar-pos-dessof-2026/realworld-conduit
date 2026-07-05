package io.github.raeperd.realworld.application.article.comment;

import io.github.raeperd.realworld.domain.article.comment.Comment;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static io.github.raeperd.realworld.domain.user.UserTestUtils.userWithEmailAndName;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentModelTest {

    @Test
    void when_fromComment_expect_nested_fields_match_comment() {
        var comment = sampleComment();

        var model = CommentModel.fromComment(comment);

        assertThat(model.getComment()).isNotNull();
        assertThat(model.getComment().getId()).isEqualTo(1L);
        assertThat(model.getComment().getBody()).isEqualTo("comment body");
    }

    @Test
    void when_fromComment_expect_timestamps_not_null() {
        var comment = sampleComment();

        var model = CommentModel.fromComment(comment);

        assertThat(model.getComment().getCreatedAt()).isNotNull();
        assertThat(model.getComment().getUpdatedAt()).isNotNull();
    }

    @Test
    void when_fromComment_expect_author_profile_mapped() {
        var comment = sampleComment();

        var model = CommentModel.fromComment(comment);

        assertThat(model.getComment().getAuthor()).isNotNull();
        assertThat(model.getComment().getAuthor().getUsername()).isEqualTo("author");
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

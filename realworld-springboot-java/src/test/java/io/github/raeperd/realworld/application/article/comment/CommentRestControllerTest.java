package io.github.raeperd.realworld.application.article.comment;

import io.github.raeperd.realworld.IntegrationTestUtils;
import io.github.raeperd.realworld.application.security.WithMockJWTUser;
import io.github.raeperd.realworld.domain.article.comment.Comment;
import io.github.raeperd.realworld.domain.article.comment.CommentService;
import io.github.raeperd.realworld.domain.jwt.JWTDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static io.github.raeperd.realworld.domain.user.UserTestUtils.userWithEmailAndName;
import static java.util.Collections.emptySet;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CommentRestController.class)
class CommentRestControllerTest {

    @MockitoBean
    private CommentService commentService;
    @MockitoBean
    private JWTDeserializer jwtDeserializer;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void when_get_comments_without_auth_expect_called_commentService() throws Exception {
        final var ARTICLE_SLUG = "article-slug";
        when(commentService.getComments(ARTICLE_SLUG)).thenReturn(emptySet());

        mockMvc.perform(get("/articles/" + ARTICLE_SLUG + "/comments"))
                .andExpect(status().isOk());

        then(commentService).should(times(1)).getComments(ARTICLE_SLUG);
    }

    @WithMockJWTUser
    @Test
    void when_get_comments_with_auth_expect_called_commentService() throws Exception {
        final var ARTICLE_SLUG = "article-slug";
        when(commentService.getComments(anyLong(), eq(ARTICLE_SLUG))).thenReturn(emptySet());

        mockMvc.perform(get("/articles/" + ARTICLE_SLUG + "/comments"))
                .andExpect(status().isOk());

        then(commentService).should(times(1)).getComments(anyLong(), eq(ARTICLE_SLUG));
    }

    @Test
    void when_post_comment_without_auth_expect_forbidden() throws Exception {
        mockMvc.perform(post("/articles/article-slug/comments")
                        .contentType(APPLICATION_JSON)
                        .content("{\"comment\":{\"body\":\"comment body\"}}"))
                .andExpect(status().isForbidden());
    }

    @WithMockJWTUser
    @Test
    void when_post_comment_with_blank_body_expect_badRequest() throws Exception {
        mockMvc.perform(post("/articles/article-slug/comments")
                        .contentType(APPLICATION_JSON)
                        .content("{\"comment\":{\"body\":\"\"}}"))
                .andExpect(status().isBadRequest());
    }

    @WithMockJWTUser
    @Test
    void when_post_comment_with_valid_body_expect_valid_commentModel() throws Exception {
        var comment = mock(Comment.class);
        when(comment.getId()).thenReturn(1L);
        when(comment.getBody()).thenReturn("comment body");
        when(comment.getCreatedAt()).thenReturn(Instant.now());
        when(comment.getUpdatedAt()).thenReturn(Instant.now());
        when(comment.getAuthor()).thenReturn(userWithEmailAndName("author@email.com", "author"));
        when(commentService.createComment(anyLong(), eq("article-slug"), eq("comment body"))).thenReturn(comment);

        mockMvc.perform(post("/articles/article-slug/comments")
                        .contentType(APPLICATION_JSON)
                        .content("{\"comment\":{\"body\":\"comment body\"}}"))
                .andExpect(status().isOk());
    }

    @Test
    void when_delete_comment_without_auth_expect_forbidden() throws Exception {
        mockMvc.perform(delete("/articles/article-slug/comments/1"))
                .andExpect(status().isForbidden());
    }

    @WithMockJWTUser
    @Test
    void when_delete_comment_with_auth_expect_ok() throws Exception {
        mockMvc.perform(delete("/articles/article-slug/comments/1"))
                .andExpect(status().isOk());

        then(commentService).should(times(1)).deleteCommentById(anyLong(), eq("article-slug"), eq(1L));
    }
}
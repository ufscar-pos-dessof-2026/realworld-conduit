package io.github.raeperd.realworld.application.article;

import tools.jackson.databind.ObjectMapper;
import io.github.raeperd.realworld.IntegrationTestUtils;
import io.github.raeperd.realworld.application.security.WithMockJWTUser;
import io.github.raeperd.realworld.domain.article.Article;
import io.github.raeperd.realworld.domain.article.ArticleContents;
import io.github.raeperd.realworld.domain.article.ArticleService;
import io.github.raeperd.realworld.domain.article.ArticleTitle;
import io.github.raeperd.realworld.domain.article.tag.Tag;
import io.github.raeperd.realworld.domain.jwt.JWTDeserializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Stream;

import static io.github.raeperd.realworld.domain.user.UserTestUtils.userWithEmailAndName;
import static java.util.Collections.emptySet;
import static java.util.Optional.empty;
import static java.util.Optional.of;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WithMockJWTUser
@WebMvcTest(ArticleRestController.class)
class ArticleRestControllerTest {

    @MockitoBean
    private ArticleService articleService;
    @MockitoBean
    private JWTDeserializer jwtDeserializer;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;


    @MethodSource("provideInvalidPostDTO")
    @ParameterizedTest
    void when_post_article_with_invalid_body_expect_status_badRequest(ArticlePostRequestDTO invalidDTO) throws Exception {
        mockMvc.perform(post("/articles")
                .contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest());
    }

    @WithAnonymousUser
    @Test
    void when_post_article_without_auth_expect_forbidden() throws Exception {
        mockMvc.perform(post("/articles")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(samplePostDTO())))
                .andExpect(status().isForbidden());
    }

    @Test
    void when_post_article_with_valid_body_expect_valid_articleModel() throws Exception {
        when(articleService.createNewArticle(anyLong(), any())).thenReturn(sampleArticle());

        mockMvc.perform(post("/articles")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(samplePostDTO())))
                .andExpect(status().isOk());
    }

    @Test
    void when_post_article_expect_response_contains_article_fields() throws Exception {
        when(articleService.createNewArticle(anyLong(), any())).thenReturn(sampleArticle());

        mockMvc.perform(post("/articles")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(samplePostDTO())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.article").isMap())
                .andExpect(jsonPath("$.article.slug").value("some-slug"))
                .andExpect(jsonPath("$.article.title").value("Some Title"))
                .andExpect(jsonPath("$.article.description").value("description"))
                .andExpect(jsonPath("$.article.body").value("body"))
                .andExpect(jsonPath("$.article.tagList").isArray())
                .andExpect(jsonPath("$.article.favorited").isBoolean())
                .andExpect(jsonPath("$.article.favoritesCount").isNumber());
    }

    @Test
    void when_post_article_with_nonempty_tags_expect_ok() throws Exception {
        when(articleService.createNewArticle(anyLong(), any())).thenReturn(sampleArticle());
        var dtoWithTags = new ArticlePostRequestDTO("Title", "description", "body", Set.of(new Tag("spring")));

        mockMvc.perform(post("/articles")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoWithTags)))
                .andExpect(status().isOk());
    }

    @Test
    void when_post_article_user_not_found_expect_internalServerError() throws Exception {
        when(articleService.createNewArticle(anyLong(), any())).thenThrow(NoSuchElementException.class);

        mockMvc.perform(post("/articles")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(samplePostDTO())))
                .andExpect(status().isInternalServerError());
    }

    @WithAnonymousUser
    @Test
    void when_get_articles_without_auth_expect_ok() throws Exception {
        when(articleService.getArticles(any())).thenReturn(Page.empty());

        mockMvc.perform(get("/articles"))
                .andExpect(status().isOk());
    }

    @WithAnonymousUser
    @Test
    void when_get_articles_by_author_without_auth_expect_ok() throws Exception {
        when(articleService.getArticlesByAuthorName(anyString(), any())).thenReturn(Page.empty());

        mockMvc.perform(get("/articles").param("author", "some-author"))
                .andExpect(status().isOk());
    }

    @WithAnonymousUser
    @Test
    void when_get_articles_by_tag_without_auth_expect_ok() throws Exception {
        when(articleService.getArticlesByTag(anyString(), any())).thenReturn(Page.empty());

        mockMvc.perform(get("/articles").param("tag", "some-tag"))
                .andExpect(status().isOk());
    }

    @WithAnonymousUser
    @Test
    void when_get_articles_by_favorited_without_auth_expect_ok() throws Exception {
        when(articleService.getArticleFavoritedByUsername(any(), any())).thenReturn(Page.empty());

        mockMvc.perform(get("/articles").param("favorited", "some-user"))
                .andExpect(status().isOk());
    }

    @Test
    void when_get_feed_with_auth_expect_ok() throws Exception {
        when(articleService.getFeedByUserId(anyLong(), any())).thenReturn(Page.empty());

        mockMvc.perform(get("/articles/feed"))
                .andExpect(status().isOk());
    }

    @WithAnonymousUser
    @Test
    void when_get_article_by_slug_not_found_expect_notFound() throws Exception {
        when(articleService.getArticleBySlug("not-found-slug")).thenReturn(empty());

        mockMvc.perform(get("/articles/{slug}", "not-found-slug"))
                .andExpect(status().isNotFound());
    }

    @WithAnonymousUser
    @Test
    void when_get_article_by_slug_found_expect_valid_articleModel() throws Exception {
        when(articleService.getArticleBySlug("some-slug")).thenReturn(of(sampleArticle()));

        mockMvc.perform(get("/articles/{slug}", "some-slug"))
                .andExpect(status().isOk());
    }

    @WithAnonymousUser
    @Test
    void when_put_article_without_auth_expect_forbidden() throws Exception {
        mockMvc.perform(put("/articles/{slug}", "some-slug")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ArticlePutRequestDTO("new title", null, null))))
                .andExpect(status().isForbidden());
    }

    @Test
    void when_put_article_with_auth_expect_valid_articleModel() throws Exception {
        when(articleService.updateArticle(anyLong(), eq("some-slug"), any())).thenReturn(sampleArticle());

        mockMvc.perform(put("/articles/{slug}", "some-slug")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ArticlePutRequestDTO("new title", null, null))))
                .andExpect(status().isOk());
    }

    @Test
    void when_put_article_with_only_description_expect_ok() throws Exception {
        when(articleService.updateArticle(anyLong(), eq("some-slug"), any())).thenReturn(sampleArticle());

        mockMvc.perform(put("/articles/{slug}", "some-slug")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ArticlePutRequestDTO(null, "new description", null))))
                .andExpect(status().isOk());
    }

    @Test
    void when_put_article_with_only_body_expect_ok() throws Exception {
        when(articleService.updateArticle(anyLong(), eq("some-slug"), any())).thenReturn(sampleArticle());

        mockMvc.perform(put("/articles/{slug}", "some-slug")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ArticlePutRequestDTO(null, null, "new body"))))
                .andExpect(status().isOk());
    }

    @Test
    void when_put_article_with_all_null_fields_expect_ok() throws Exception {
        when(articleService.updateArticle(anyLong(), eq("some-slug"), any())).thenReturn(sampleArticle());

        mockMvc.perform(put("/articles/{slug}", "some-slug")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ArticlePutRequestDTO(null, null, null))))
                .andExpect(status().isOk());
    }

    @Test
    void when_put_article_not_found_expect_internalServerError() throws Exception {
        when(articleService.updateArticle(anyLong(), eq("not-found"), any())).thenThrow(NoSuchElementException.class);

        mockMvc.perform(put("/articles/{slug}", "not-found")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ArticlePutRequestDTO("title", null, null))))
                .andExpect(status().isInternalServerError());
    }

    @WithAnonymousUser
    @Test
    void when_favorite_article_without_auth_expect_forbidden() throws Exception {
        mockMvc.perform(post("/articles/{slug}/favorite", "some-slug"))
                .andExpect(status().isForbidden());
    }

    @Test
    void when_favorite_article_with_auth_expect_valid_articleModel() throws Exception {
        when(articleService.favoriteArticle(anyLong(), eq("some-slug"))).thenReturn(sampleArticle());

        mockMvc.perform(post("/articles/{slug}/favorite", "some-slug"))
                .andExpect(status().isOk());
    }

    @WithAnonymousUser
    @Test
    void when_unfavorite_article_without_auth_expect_forbidden() throws Exception {
        mockMvc.perform(delete("/articles/{slug}/favorite", "some-slug"))
                .andExpect(status().isForbidden());
    }

    @Test
    void when_unfavorite_article_with_auth_expect_valid_articleModel() throws Exception {
        when(articleService.unfavoriteArticle(anyLong(), eq("some-slug"))).thenReturn(sampleArticle());

        mockMvc.perform(delete("/articles/{slug}/favorite", "some-slug"))
                .andExpect(status().isOk());
    }

    @WithAnonymousUser
    @Test
    void when_delete_article_without_auth_expect_forbidden() throws Exception {
        mockMvc.perform(delete("/articles/{slug}", "some-slug"))
                .andExpect(status().isForbidden());
    }

    @Test
    void when_delete_article_with_auth_expect_no_content() throws Exception {
        mockMvc.perform(delete("/articles/{slug}", "some-slug"))
                .andExpect(status().isNoContent());
    }

    private static Stream<Arguments> provideInvalidPostDTO() {
        return Stream.of(
                Arguments.of(new ArticlePostRequestDTO(null, "description", "body", emptySet())),
                Arguments.of(new ArticlePostRequestDTO("title", null, "body", emptySet())),
                Arguments.of(new ArticlePostRequestDTO("title", "description", null, emptySet())),
                Arguments.of(new ArticlePostRequestDTO("title", "description", "body", null)),
                Arguments.of(new ArticlePostRequestDTO(" ", "description", "body", emptySet())),
                Arguments.of(new ArticlePostRequestDTO("title", " ", "body", emptySet())),
                Arguments.of(new ArticlePostRequestDTO("title", "description", " ", emptySet())));
    }

    private ArticlePostRequestDTO samplePostDTO() {
        return new ArticlePostRequestDTO("Some Title", "description", "body", emptySet());
    }

    private Article sampleArticle() {
        var article = mock(Article.class);
        var contents = mock(ArticleContents.class);
        var title = mock(ArticleTitle.class);
        when(title.getSlug()).thenReturn("some-slug");
        when(title.getTitle()).thenReturn("Some Title");
        when(contents.getTitle()).thenReturn(title);
        when(contents.getDescription()).thenReturn("description");
        when(contents.getBody()).thenReturn("body");
        when(contents.getTags()).thenReturn(Set.of(new Tag("java")));
        when(article.getContents()).thenReturn(contents);
        when(article.getCreatedAt()).thenReturn(Instant.now());
        when(article.getUpdatedAt()).thenReturn(Instant.now());
        when(article.isFavorited()).thenReturn(false);
        when(article.getFavoritedCount()).thenReturn(0);
        when(article.getAuthor()).thenReturn(userWithEmailAndName("author@email.com", "author"));
        return article;
    }
}
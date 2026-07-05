package io.github.raeperd.realworld.domain.article;

import io.github.raeperd.realworld.domain.article.tag.Tag;
import io.github.raeperd.realworld.domain.article.tag.TagService;
import io.github.raeperd.realworld.domain.user.User;
import io.github.raeperd.realworld.domain.user.UserFindService;
import io.github.raeperd.realworld.domain.user.UserName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.NoSuchElementException;
import java.util.Set;

import static java.util.Optional.empty;
import static java.util.Optional.of;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    private ArticleService articleService;

    @Mock
    private UserFindService userFindService;
    @Mock
    private TagService tagService;
    @Mock
    private ArticleRepository repository;

    @Spy
    private User author;

    @BeforeEach
    public void initializeService() {
        articleService = new ArticleService(userFindService, tagService, repository);
    }

    @Test
    void when_author_not_found_expect_NoSuchElementException(@Mock ArticleContents contents) {
        when(userFindService.findById(anyLong())).thenReturn(empty());

        assertThatThrownBy(() ->
                articleService.createNewArticle(1L, contents)
        ).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void given_author_createNewArticle_then_tagService_reloadTags(@Mock ArticleContents contents, @Mock Set<Tag> tags) {
        given(contents.getTags()).willReturn(tags);
        given(userFindService.findById(1L)).willReturn(of(author));
        given(repository.save(any())).willReturn(mock(Article.class));

        articleService.createNewArticle(1L, contents);

        then(tagService).should(times(1)).reloadAllTagsIfAlreadyPresent(tags);
    }

    @Test
    void given_author_createNewArticle_then_author_writeArticle_contents(@Mock ArticleContents contents) {
        given(userFindService.findById(1L)).willReturn(of(author));
        given(repository.save(any())).willReturn(mock(Article.class));

        articleService.createNewArticle(1L, contents);

        then(author).should(times(1)).writeArticle(contents);
    }

    @Test
    void given_author_writeArticle_then_userRepository_save(@Mock ArticleContents contents, @Mock Article article) {
        given(userFindService.findById(1L)).willReturn(of(author));
        given(author.writeArticle(contents)).willReturn(article);
        given(repository.save(article)).willReturn(article);

        articleService.createNewArticle(1L, contents);

        then(repository).should(times(1)).save(article);
    }

    @Test
    void when_delete_article_notExists_expect_NoSuchElementException() {
        when(userFindService.findById(1L)).thenReturn(empty());

        assertThatThrownBy(() ->
                articleService.deleteArticleBySlug(1L, "not-exists")
        ).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void when_getArticles_expect_repository_findAll_called(@Mock Pageable pageable, @Mock Page<Article> page) {
        given(repository.findAll(pageable)).willReturn(page);

        articleService.getArticles(pageable);

        then(repository).should(times(1)).findAll(pageable);
    }

    @Test
    void when_getFeedByUserId_user_not_found_expect_NoSuchElementException(@Mock Pageable pageable) {
        when(userFindService.findById(1L)).thenReturn(empty());

        assertThatThrownBy(() -> articleService.getFeedByUserId(1L, pageable))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void given_user_found_getFeedByUserId_expect_repository_findAllByUserFavoritedContains_called(@Mock Pageable pageable, @Mock Page<Article> page) {
        given(userFindService.findById(1L)).willReturn(of(author));
        given(repository.findAllByUserFavoritedContains(author, pageable)).willReturn(page);

        articleService.getFeedByUserId(1L, pageable);

        then(repository).should(times(1)).findAllByUserFavoritedContains(author, pageable);
    }

    @Test
    void when_getArticleFavoritedByUsername_user_not_found_expect_empty_page(@Mock Pageable pageable) {
        when(userFindService.findByUsername(any(UserName.class))).thenReturn(empty());

        var result = articleService.getArticleFavoritedByUsername(new UserName("nonexistent"), pageable);

        assertThat(result).isEmpty();
    }

    @Test
    void given_user_found_getArticleFavoritedByUsername_expect_repository_findAllByUserFavoritedContains_called(@Mock Pageable pageable, @Mock Page<Article> page) {
        var username = new UserName("existing-user");
        given(userFindService.findByUsername(username)).willReturn(of(author));
        given(repository.findAllByUserFavoritedContains(author, pageable)).willReturn(page);

        articleService.getArticleFavoritedByUsername(username, pageable);

        then(repository).should(times(1)).findAllByUserFavoritedContains(author, pageable);
    }

    @Test
    void when_getArticlesByAuthorName_expect_repository_findAllByAuthorProfileUserName_called(@Mock Pageable pageable, @Mock Page<Article> page) {
        var authorName = new UserName("author");
        given(repository.findAllByAuthorProfileUserName(authorName, pageable)).willReturn(page);

        articleService.getArticlesByAuthorName("author", pageable);

        then(repository).should(times(1)).findAllByAuthorProfileUserName(authorName, pageable);
    }

    @Test
    void when_getArticlesByTag_tag_not_found_expect_empty_page(@Mock Pageable pageable) {
        when(tagService.findByValue("nonexistent")).thenReturn(empty());

        var result = articleService.getArticlesByTag("nonexistent", pageable);

        assertThat(result).isEmpty();
    }

    @Test
    void given_tag_found_getArticlesByTag_expect_repository_findAllByContentsTagsContains_called(@Mock Tag tag, @Mock Pageable pageable, @Mock Page<Article> page) {
        given(tagService.findByValue("existing-tag")).willReturn(of(tag));
        given(repository.findAllByContentsTagsContains(tag, pageable)).willReturn(page);

        articleService.getArticlesByTag("existing-tag", pageable);

        then(repository).should(times(1)).findAllByContentsTagsContains(tag, pageable);
    }

    @Test
    void when_getArticleBySlug_expect_repository_findFirstByContentsTitleSlug_called(@Mock Article article) {
        given(repository.findFirstByContentsTitleSlug("some-slug")).willReturn(of(article));

        var result = articleService.getArticleBySlug("some-slug");

        assertThat(result).contains(article);
        then(repository).should(times(1)).findFirstByContentsTitleSlug("some-slug");
    }

    @Test
    void when_updateArticle_user_not_found_expect_NoSuchElementException(@Mock Article article, @Mock ArticleUpdateRequest request) {
        when(userFindService.findById(1L)).thenReturn(empty());
        when(repository.findFirstByContentsTitleSlug("slug")).thenReturn(of(article));

        assertThatThrownBy(() -> articleService.updateArticle(1L, "slug", request))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void when_updateArticle_article_not_found_expect_NoSuchElementException(@Mock ArticleUpdateRequest request) {
        when(userFindService.findById(1L)).thenReturn(of(author));
        when(repository.findFirstByContentsTitleSlug("slug")).thenReturn(empty());

        assertThatThrownBy(() -> articleService.updateArticle(1L, "slug", request))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void when_favoriteArticle_not_found_expect_NoSuchElementException() {
        when(userFindService.findById(1L)).thenReturn(empty());
        when(repository.findFirstByContentsTitleSlug("slug")).thenReturn(empty());

        assertThatThrownBy(() -> articleService.favoriteArticle(1L, "slug"))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void given_user_and_article_favoriteArticle_expect_user_favoriteArticle_called(@Mock Article article) {
        given(userFindService.findById(1L)).willReturn(of(author));
        given(repository.findFirstByContentsTitleSlug("slug")).willReturn(of(article));
        doReturn(article).when(author).favoriteArticle(article);

        articleService.favoriteArticle(1L, "slug");

        then(author).should(times(1)).favoriteArticle(article);
    }

    @Test
    void when_unfavoriteArticle_not_found_expect_NoSuchElementException() {
        when(userFindService.findById(1L)).thenReturn(empty());
        when(repository.findFirstByContentsTitleSlug("slug")).thenReturn(empty());

        assertThatThrownBy(() -> articleService.unfavoriteArticle(1L, "slug"))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void given_user_and_article_unfavoriteArticle_expect_user_unfavoriteArticle_called(@Mock Article article) {
        given(userFindService.findById(1L)).willReturn(of(author));
        given(repository.findFirstByContentsTitleSlug("slug")).willReturn(of(article));
        doReturn(article).when(author).unfavoriteArticle(article);

        articleService.unfavoriteArticle(1L, "slug");

        then(author).should(times(1)).unfavoriteArticle(article);
    }

    @Test
    void given_user_found_deleteArticleBySlug_expect_repository_deleteArticle_called() {
        given(userFindService.findById(1L)).willReturn(of(author));

        articleService.deleteArticleBySlug(1L, "slug");

        then(repository).should(times(1)).deleteArticleByAuthorAndContentsTitleSlug(author, "slug");
    }
}
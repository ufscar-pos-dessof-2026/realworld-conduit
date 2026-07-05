package io.github.raeperd.realworld.domain.article;

import io.github.raeperd.realworld.domain.user.UserName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Collections;
import java.util.stream.Stream;

import static io.github.raeperd.realworld.domain.user.UserTestUtils.databaseUser;
import static java.util.Collections.emptySet;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@EnableJpaAuditing
@DataJpaTest
class ArticleRepositoryTest {

    @Autowired
    private ArticleRepository repository;

    @MethodSource("provideInvalidArticle")
    @ParameterizedTest
    void when_save_invalid_article_expect_DataIntegrityViolationException(Article invalidArticle) {
        assertThatThrownBy(() ->
                repository.save(invalidArticle)
        ).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void when_save_article_expect_auditing_works() {
        var contentsToSave = new ArticleContents("description", ArticleTitle.of("some title"), "body", emptySet());
        var articleToSave = databaseUser().writeArticle(contentsToSave);

        var articleSaved = repository.save(articleToSave);

        assertThat(articleSaved).hasNoNullFieldsOrProperties();
    }

    @Test
    void when_findAll_with_pageable_expect_articles_returned() {
        var contentsToSave = new ArticleContents("description", ArticleTitle.of("pageable test title"), "body", emptySet());
        repository.save(databaseUser().writeArticle(contentsToSave));

        var result = repository.findAll(PageRequest.of(0, 10));

        assertThat(result).isNotEmpty();
    }

    @Test
    void when_findFirstByContentsTitleSlug_with_existing_slug_expect_article_found() {
        var contentsToSave = new ArticleContents("description", ArticleTitle.of("find by slug title"), "body", emptySet());
        repository.save(databaseUser().writeArticle(contentsToSave));

        var result = repository.findFirstByContentsTitleSlug("find-by-slug-title");

        assertThat(result).isPresent();
    }

    @Test
    void when_findFirstByContentsTitleSlug_with_nonexistent_slug_expect_empty() {
        var result = repository.findFirstByContentsTitleSlug("slug-that-does-not-exist");

        assertThat(result).isEmpty();
    }

    @Test
    void when_findAllByAuthorProfileUserName_expect_articles_returned() {
        var contentsToSave = new ArticleContents("description", ArticleTitle.of("author name test title"), "body", emptySet());
        repository.save(databaseUser().writeArticle(contentsToSave));

        var result = repository.findAllByAuthorProfileUserName(new UserName("databaseUser"), PageRequest.of(0, 10));

        assertThat(result).isNotEmpty();
    }

    @Test
    void when_deleteArticleByAuthorAndContentsTitleSlug_expect_article_deleted() {
        var contentsToSave = new ArticleContents("description", ArticleTitle.of("delete test title"), "body", emptySet());
        var author = databaseUser();
        repository.save(author.writeArticle(contentsToSave));

        repository.deleteArticleByAuthorAndContentsTitleSlug(author, "delete-test-title");

        assertThat(repository.findFirstByContentsTitleSlug("delete-test-title")).isEmpty();
    }

    private static Stream<Arguments> provideInvalidArticle() {
        return provideInvalidArticleContents()
                .map(invalidArticleContents -> new Article(databaseUser(), invalidArticleContents))
                .map(Arguments::of);
    }

    private static Stream<ArticleContents> provideInvalidArticleContents() {
        return Stream.of(
                new ArticleContents(null, null, null, emptySet()),
                new ArticleContents("description", null,  null, emptySet()),
                new ArticleContents(null, ArticleTitle.of("title"),  null, emptySet()),
                new ArticleContents(null, null,  "body", emptySet())
        );
    }

}
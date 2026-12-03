package com.grioteproject.platform.content.application;

import com.grioteproject.platform.content.domain.model.Article;
import com.grioteproject.platform.content.domain.model.ArticleSearch;
import com.grioteproject.platform.content.domain.port.ArticleStore;
import com.grioteproject.platform.shared.publication.ReviewStatus;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * An ArticleStore that keeps copies, like a database: an article changed and not saved is
 * unchanged when read back. Views live beside the copy, as in SQL a save never writes them.
 */
public class InMemoryArticleStore implements ArticleStore {

    private final Map<Long, Article> articles = new LinkedHashMap<>();
    private final Map<Long, Long> views = new LinkedHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    public Article stored(Long id) {
        return findById(id).orElseThrow();
    }

    public boolean contains(Long id) {
        return articles.containsKey(id);
    }

    public long views(Long id) {
        return views.getOrDefault(id, 0L);
    }

    @Override
    public Optional<Article> findById(Long id) {
        return Optional.ofNullable(articles.get(id)).map(this::copy);
    }

    @Override
    public List<Article> search(ArticleSearch search) {
        return articles.values().stream().filter(article -> matches(article, search))
                .sorted(Comparator.comparing(Article::getId).reversed()).map(this::copy).toList();
    }

    @Override
    public long count(ArticleSearch search) {
        return articles.values().stream().filter(article -> matches(article, search)).count();
    }

    private static boolean matches(Article article, ArticleSearch search) {
        return (search.everything() || article.getReview().status() == ReviewStatus.PUBLISHED
                || article.getAuthorId().equals(search.visibleTo()))
                && (search.authorId() == null || article.getAuthorId().equals(search.authorId()))
                && (search.categoryId() == null || search.categoryId().equals(article.getCategoryId()))
                && (search.kind() == null || search.kind() == article.getKind())
                && (search.status() == null || article.getReview().status() == search.status());
    }

    @Override
    public boolean slugTaken(String slug) {
        return articles.values().stream().anyMatch(article -> article.getSlug().equals(slug));
    }

    @Override
    public Article save(Article article) {
        Article row = article.toBuilder().tagIds(new ArrayList<>(article.getTagIds())).build();
        if (row.getId() == null) row.setId(ids.incrementAndGet());
        else row.setSlug(articles.get(row.getId()).getSlug());
        articles.put(row.getId(), row);
        return copy(row);
    }

    @Override
    public void delete(Long id) {
        articles.remove(id);
    }

    @Override
    public int publishDue(Instant now) {
        List<Article> due = articles.values().stream()
                .filter(article -> article.getScheduledAt() != null && !article.getScheduledAt().isAfter(now)).toList();
        due.forEach(article -> article.moveTo(article.getReview().approve(now)));
        return due.size();
    }

    @Override
    public void incrementViews(Long articleId) {
        views.merge(articleId, 1L, Long::sum);
    }

    private Article copy(Article article) {
        return article.toBuilder().tagIds(new ArrayList<>(article.getTagIds())).viewCount(views(article.getId())).build();
    }
}

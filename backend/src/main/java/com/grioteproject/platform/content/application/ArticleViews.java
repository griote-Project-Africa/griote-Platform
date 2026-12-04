package com.grioteproject.platform.content.application;

import com.grioteproject.platform.account.application.AccountDirectory;
import com.grioteproject.platform.account.application.AccountSummary;
import com.grioteproject.platform.content.domain.model.Article;
import com.grioteproject.platform.taxonomy.application.TaxonomyService;
import com.grioteproject.platform.taxonomy.domain.model.Category;
import com.grioteproject.platform.taxonomy.domain.model.Tag;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/** Resolves authors, categories and tags of articles: one query for each, whatever the number of articles. */
final class ArticleViews {

    private final TaxonomyService taxonomy;
    private final AccountDirectory accounts;

    ArticleViews(TaxonomyService taxonomy, AccountDirectory accounts) {
        this.taxonomy = taxonomy;
        this.accounts = accounts;
    }

    ArticleView of(Article article) {
        return ofAll(List.of(article)).get(0);
    }

    List<ArticleView> ofAll(List<Article> articles) {
        Set<Long> authorIds = articles.stream().map(Article::getAuthorId).collect(Collectors.toSet());
        Set<Long> categoryIds = articles.stream().map(Article::getCategoryId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> tagIds = articles.stream().flatMap(article -> article.getTagIds().stream()).collect(Collectors.toSet());
        Map<Long, AccountSummary> authors = accounts.findAll(authorIds);
        Map<Long, Category> categories = taxonomy.findCategories(categoryIds);
        Map<Long, Tag> tags = taxonomy.findTags(tagIds);
        return articles.stream().map(article -> new ArticleView(article, authors.get(article.getAuthorId()),
                article.getCategoryId() == null ? null : categories.get(article.getCategoryId()),
                article.getTagIds().stream().map(tags::get).filter(Objects::nonNull).toList())).toList();
    }
}

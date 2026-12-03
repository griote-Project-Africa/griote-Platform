package com.grioteproject.platform.content.api.dto;

import com.grioteproject.platform.account.application.AccountSummary;
import com.grioteproject.platform.content.application.ArticleView;
import com.grioteproject.platform.content.domain.model.Article;
import com.grioteproject.platform.storage.domain.StoredFiles;
import com.grioteproject.platform.taxonomy.domain.model.Category;
import com.grioteproject.platform.taxonomy.domain.model.Tag;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

/** An article in the snake_case shape of the frontend. The author's email is never part of it. */
public record ArticleResponse(
        @JsonProperty("article_id") Long articleId,
        @JsonProperty("author_id") Long authorId,
        @JsonProperty("category_id") Long categoryId,
        String kind,
        String title,
        String slug,
        String subtitle,
        String content,
        @JsonProperty("cover_image_url") String coverImageUrl,
        String status,
        @JsonProperty("rejection_reason") String rejectionReason,
        @JsonProperty("read_time_minutes") int readTimeMinutes,
        @JsonProperty("view_count") long viewCount,
        @JsonProperty("published_at") Instant publishedAt,
        @JsonProperty("scheduled_at") Instant scheduledAt,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("updated_at") Instant updatedAt,
        AuthorRef author,
        CategoryRef category,
        List<TagRef> tags) {

    public record AuthorRef(@JsonProperty("user_id") Long userId, @JsonProperty("first_name") String firstName,
                            @JsonProperty("last_name") String lastName) {
    }

    public record CategoryRef(@JsonProperty("category_id") Long categoryId, String name, String slug) {
    }

    public record TagRef(@JsonProperty("tag_id") Long tagId, String name, String slug) {
    }

    public static ArticleResponse of(ArticleView view) {
        Article article = view.article();
        AccountSummary author = view.author();
        Category category = view.category();
        return new ArticleResponse(article.getId(), article.getAuthorId(), article.getCategoryId(), article.getKind().name(), article.getTitle(),
                article.getSlug(), article.getSubtitle(), article.getContent(), StoredFiles.publicPath(article.getCoverImage()),
                article.getReview().status().name(), article.getReview().rejectionReason(), article.getReadTimeMinutes(),
                article.getViewCount(), article.getReview().publishedAt(), article.getScheduledAt(), article.getCreatedAt(),
                article.getUpdatedAt(),
                author == null ? null : new AuthorRef(author.id(), author.firstName(), author.lastName()),
                category == null ? null : new CategoryRef(category.getId(), category.getName(), category.getSlug()),
                view.tags().stream().map(ArticleResponse::tag).toList());
    }

    private static TagRef tag(Tag tag) {
        return new TagRef(tag.getId(), tag.getName(), tag.getSlug());
    }
}

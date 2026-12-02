package com.grioteproject.platform.taxonomy.api.dto;

import com.grioteproject.platform.taxonomy.domain.model.Category;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record CategoryResponse(
        @JsonProperty("category_id") Long categoryId,
        String name,
        String slug,
        String description,
        String color,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("updated_at") Instant updatedAt) {

    public static CategoryResponse of(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getSlug(), category.getDescription(),
                category.getColor(), category.getCreatedAt(), category.getUpdatedAt());
    }
}

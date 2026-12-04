package com.grioteproject.platform.site.api.dto;

import com.grioteproject.platform.site.domain.model.MediaImage;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record MediaImageResponse(
        @JsonProperty("image_id") Long imageId,
        String url,
        String name,
        @JsonProperty("content_type") String contentType,
        @JsonProperty("size_bytes") long sizeBytes,
        @JsonProperty("created_at") Instant createdAt) {

    public static MediaImageResponse of(MediaImage image) {
        return new MediaImageResponse(image.id(), image.url(), image.name(), image.contentType(), image.sizeBytes(),
                image.createdAt());
    }
}

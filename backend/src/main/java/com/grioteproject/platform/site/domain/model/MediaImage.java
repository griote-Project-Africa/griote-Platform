package com.grioteproject.platform.site.domain.model;

import com.grioteproject.platform.shared.exception.BadRequestException;

import java.time.Instant;

/** A picture of the library: where it is served, and the name the team finds it by. */
public record MediaImage(Long id, String url, String name, String contentType, long sizeBytes, Long uploadedBy,
                         Instant createdAt) {

    private static final int MAX_NAME_LENGTH = 255;

    public MediaImage {
        if (name == null || name.isBlank()) throw new BadRequestException("Donnez un nom à l'image.");
        name = name.strip();
        if (name.length() > MAX_NAME_LENGTH) name = name.substring(0, MAX_NAME_LENGTH);
    }

    public MediaImage renamed(String newName) {
        return new MediaImage(id, url, newName, contentType, sizeBytes, uploadedBy, createdAt);
    }
}

package com.grioteproject.platform.content.domain.model;

import com.grioteproject.platform.shared.exception.BadRequestException;

import java.time.Instant;

/** What a reader says under an article: plain text, written once and never edited. */
public record Comment(Long id, Long articleId, Long authorId, String body, Instant createdAt) {

    public static final int MAX_LENGTH = 2000;

    public static Comment write(Long articleId, Long authorId, String text, Instant now) {
        if (text == null || text.isBlank()) throw new BadRequestException("Le commentaire ne peut pas être vide.");
        String body = text.strip();
        if (body.length() > MAX_LENGTH) {
            throw new BadRequestException("Un commentaire ne doit pas dépasser " + MAX_LENGTH + " caractères.");
        }
        return new Comment(null, articleId, authorId, body, now);
    }
}

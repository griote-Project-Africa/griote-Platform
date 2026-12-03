package com.grioteproject.platform.content.domain.model;

import com.grioteproject.platform.shared.exception.BadRequestException;

import java.time.Instant;

/** The time the team picks for something to go online. */
final class PublicationDate {

    private PublicationDate() {
    }

    static Instant ahead(Instant at, Instant now) {
        if (at == null) throw new BadRequestException("Choisissez la date et l'heure de publication.");
        if (!at.isAfter(now)) throw new BadRequestException("La date de publication doit être dans le futur.");
        return at;
    }
}

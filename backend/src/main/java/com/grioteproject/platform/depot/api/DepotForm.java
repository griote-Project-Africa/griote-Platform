package com.grioteproject.platform.depot.api;

import com.grioteproject.platform.shared.exception.BadRequestException;
import com.grioteproject.platform.shared.publication.ReviewStatus;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Reads the text parts of the multipart depot form, which arrive as strings. */
final class DepotForm {

    private static final ObjectMapper JSON = new ObjectMapper();

    private DepotForm() {
    }

    /** The id of a category: absent or empty means none. */
    static Long id(String raw, String field) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return Long.valueOf(raw.trim());
        } catch (NumberFormatException notANumber) {
            throw new BadRequestException("Valeur invalide pour " + field + ".");
        }
    }

    /** A JSON array of ids ({@code [1,"2"]}) or a comma-separated list; absent means "not given". */
    static List<Long> ids(String raw) {
        if (raw == null) return null;
        String text = raw.trim();
        if (text.isEmpty()) return new ArrayList<>();
        try {
            if (text.startsWith("[")) {
                List<Object> parts = JSON.readValue(text, new TypeReference<>() { });
                return parts.stream().map(part -> id(String.valueOf(part), "tag_ids")).toList();
            }
            return List.of(text.split(",")).stream().map(part -> id(part, "tag_ids")).toList();
        } catch (JsonProcessingException malformed) {
            throw new BadRequestException("tag_ids doit être une liste d'identifiants.");
        }
    }

    static ReviewStatus status(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return ReviewStatus.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException unknown) {
            throw new BadRequestException("Statut invalide : " + raw);
        }
    }
}

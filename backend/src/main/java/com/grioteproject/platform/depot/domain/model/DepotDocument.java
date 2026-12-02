package com.grioteproject.platform.depot.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Locale;

/** One file of a depot, kept in object storage under {@code storageKey}. */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class DepotDocument {

    private Long id;

    private Long depotId;

    private Long uploaderId;

    private String storageKey;

    private String filename;

    private String fileType;

    private Long fileSize;

    private String description;

    private long downloadCount;

    @Builder.Default
    private Instant createdAt = Instant.now();

    @Builder.Default
    private Instant updatedAt = Instant.now();

    /** The extension without its dot, lower case; empty when the name has none. */
    public String fileExtension() {
        int dot = filename == null ? -1 : filename.lastIndexOf('.');
        return dot >= 0 && dot < filename.length() - 1 ? filename.substring(dot + 1).toLowerCase(Locale.ROOT) : "";
    }
}

package com.grioteproject.platform.depot.api.dto;

import com.grioteproject.platform.depot.domain.model.DepotDocument;
import com.grioteproject.platform.storage.domain.StoredFiles;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/**
 * A document as the frontend reads it. {@code url} and {@code file_url} are the same link: the
 * counted download route once the depot is published, the plain file route before that.
 */
public record DocumentResponse(
        @JsonProperty("document_id") Long documentId,
        @JsonProperty("depot_id") Long depotId,
        @JsonProperty("owner_id") Long ownerId,
        String filename,
        String url,
        @JsonProperty("file_url") String fileUrl,
        @JsonProperty("file_type") String fileType,
        @JsonProperty("file_size") Long fileSize,
        String description,
        @JsonProperty("download_count") long downloadCount,
        @JsonProperty("file_extension") String fileExtension,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("updated_at") Instant updatedAt) {

    public static DocumentResponse of(DepotDocument document, boolean depotPublished) {
        String link = depotPublished
                ? "/api/depots/" + document.getDepotId() + "/documents/" + document.getId() + "/download"
                : StoredFiles.publicPath(document.getStorageKey());
        return new DocumentResponse(document.getId(), document.getDepotId(), document.getUploaderId(),
                document.getFilename(), link, link, document.getFileType(), document.getFileSize(),
                document.getDescription(), document.getDownloadCount(), document.fileExtension(),
                document.getCreatedAt(), document.getUpdatedAt());
    }
}

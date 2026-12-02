package com.grioteproject.platform.depot.domain.model;

import java.util.Set;

/** The kinds of file a depot accepts: documents, images, archives and light media. */
public final class DocumentTypes {

    private static final Set<String> ALLOWED = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/gif", "image/bmp", "image/svg+xml", "image/tiff",
            "image/heic", "image/heif",
            "application/pdf",
            "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "text/csv",
            "application/vnd.ms-powerpoint", "application/vnd.openxmlformats-officedocument.presentationml.presentation",
            "text/plain", "text/markdown", "application/rtf",
            "application/vnd.oasis.opendocument.text", "application/vnd.oasis.opendocument.spreadsheet",
            "application/vnd.oasis.opendocument.presentation",
            "application/zip", "application/x-zip-compressed", "application/vnd.rar", "application/x-rar-compressed",
            "application/x-7z-compressed", "application/x-tar", "application/gzip",
            "audio/mpeg", "audio/wav", "audio/ogg", "video/mp4", "video/webm");

    private DocumentTypes() {
    }

    public static boolean accepts(String contentType) {
        return contentType != null && ALLOWED.contains(contentType.toLowerCase().split(";")[0].trim());
    }
}

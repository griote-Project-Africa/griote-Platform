package com.grioteproject.platform.shared.dto;

import com.grioteproject.platform.shared.exception.ErrorCode;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * What a failed request answers with.
 *
 * {@code code} is what a client branches on; {@code message} is what a person reads.
 * {@code reference} appears only on faults the caller cannot fix, and is the same string
 * printed beside the stack trace — a bug report quoting it points straight at the log line.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        ErrorCode code,
        String message,
        String path,
        Instant timestamp,
        /** Field name to message, on validation failures only. */
        Map<String, String> fields,
        /** The same failures as a list, the shape the frontend reads today. */
        List<Detail> details,
        String reference) {

    public record Detail(String field, String message) {
    }

    public static ApiError of(ErrorCode code, String message, String path) {
        return new ApiError(code, message, path, Instant.now(), null, null, null);
    }

    public static ApiError fields(String message, String path, Map<String, String> fields) {
        List<Detail> details = fields.entrySet().stream()
                .map(entry -> new Detail(entry.getKey(), entry.getValue())).toList();
        return new ApiError(ErrorCode.VALIDATION_FAILED, message, path, Instant.now(), fields, details, null);
    }

    public static ApiError referenced(ErrorCode code, String message, String path, String reference) {
        return new ApiError(code, message, path, Instant.now(), null, null, reference);
    }

    /** The frontend still reads {@code data.error} on some screens; same sentence as {@code message}. */
    @JsonProperty("error")
    public String error() {
        return message;
    }
}

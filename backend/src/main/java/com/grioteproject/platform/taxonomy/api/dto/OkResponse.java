package com.grioteproject.platform.taxonomy.api.dto;

/** What a successful delete answers: the frontend only checks that it did not fail. */
public record OkResponse(boolean ok) {
}

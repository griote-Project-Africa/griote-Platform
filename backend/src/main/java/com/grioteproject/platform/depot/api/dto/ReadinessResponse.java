package com.grioteproject.platform.depot.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Whether a depot can be submitted, and what it still lacks, in French, for the form to show. */
public record ReadinessResponse(boolean ready, @JsonProperty("missing") List<String> missing) {
}

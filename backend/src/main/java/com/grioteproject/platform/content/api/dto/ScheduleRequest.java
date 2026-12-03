package com.grioteproject.platform.content.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

/** When an article or an announcement should go online, as an ISO instant. */
public record ScheduleRequest(
        @JsonProperty("scheduled_at") @NotNull(message = "Choisissez la date et l'heure de publication.") Instant scheduledAt) {
}

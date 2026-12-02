package com.grioteproject.platform.member.api.dto;

import jakarta.validation.constraints.NotNull;

public record ContactPreferenceRequest(@NotNull(message = "Précisez si l'on peut vous écrire.") Boolean contactable) {
}

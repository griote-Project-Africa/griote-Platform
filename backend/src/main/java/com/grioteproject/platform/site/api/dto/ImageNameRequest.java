package com.grioteproject.platform.site.api.dto;

import jakarta.validation.constraints.NotBlank;

public record ImageNameRequest(@NotBlank(message = "Donnez un nom à l'image.") String name) {
}

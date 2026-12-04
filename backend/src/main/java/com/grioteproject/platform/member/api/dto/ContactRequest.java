package com.grioteproject.platform.member.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactRequest(@NotBlank(message = "Le message ne peut pas être vide.")
                             @Size(max = 2000, message = "Un message ne doit pas dépasser 2000 caractères.") String message) {
}

package com.grioteproject.platform.content.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentRequest(@NotBlank(message = "Le commentaire ne peut pas être vide.")
                             @Size(max = 2000, message = "Un commentaire ne doit pas dépasser 2000 caractères.") String content) {
}

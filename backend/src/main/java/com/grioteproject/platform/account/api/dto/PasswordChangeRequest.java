package com.grioteproject.platform.account.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordChangeRequest(
        @NotBlank(message = "Ancien et nouveau mot de passe requis.") String oldPassword,
        @NotBlank(message = "Ancien et nouveau mot de passe requis.") @Size(max = 128) String newPassword) {
}

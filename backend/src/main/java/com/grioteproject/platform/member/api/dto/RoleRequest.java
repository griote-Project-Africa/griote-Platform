package com.grioteproject.platform.member.api.dto;

import com.grioteproject.platform.account.domain.model.Role;

import jakarta.validation.constraints.NotNull;

public record RoleRequest(@NotNull(message = "Rôle invalide.") Role role) {
}

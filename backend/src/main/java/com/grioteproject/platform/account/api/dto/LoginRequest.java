package com.grioteproject.platform.account.api.dto;

import com.grioteproject.platform.account.application.Credentials;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {

    public Credentials toCredentials() {
        return new Credentials(email, password);
    }
}

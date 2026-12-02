package com.grioteproject.platform.member.api.dto;

import com.grioteproject.platform.account.application.NewAdmin;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdminCreateRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 128) String password,
        @JsonProperty("first_name") @NotBlank @Size(max = 100) String firstName,
        @JsonProperty("last_name") @NotBlank @Size(max = 100) String lastName) {

    public NewAdmin toNewAdmin() {
        return new NewAdmin(email, password, firstName, lastName);
    }
}

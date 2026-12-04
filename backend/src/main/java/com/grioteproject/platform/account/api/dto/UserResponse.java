package com.grioteproject.platform.account.api.dto;

import com.grioteproject.platform.account.application.AccountSummary;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/**
 * An account as the frontend reads it: snake_case, and the verified flag under both names it has
 * been known by ({@code is_email_verified} at sign-in, {@code email_verified} elsewhere).
 */
public record UserResponse(
        @JsonProperty("user_id") Long userId,
        @JsonProperty("first_name") String firstName,
        @JsonProperty("last_name") String lastName,
        String email,
        String role,
        @JsonProperty("is_email_verified") boolean isEmailVerified,
        @JsonProperty("email_verified") boolean emailVerified,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("updated_at") Instant updatedAt) {

    public static UserResponse of(AccountSummary account) {
        return new UserResponse(account.id(), account.firstName(), account.lastName(), account.email(),
                account.role().name(), account.emailVerified(), account.emailVerified(),
                account.createdAt(), account.updatedAt());
    }
}

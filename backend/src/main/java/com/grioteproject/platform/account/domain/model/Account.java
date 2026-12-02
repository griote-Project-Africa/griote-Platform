package com.grioteproject.platform.account.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * What lets a person sign in: an email, a password, a role. The public profile is the member
 * module's.
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    private Long id;

    private String email;

    private String passwordHash;

    private String firstName;

    private String lastName;

    @Builder.Default
    private Role role = Role.USER;

    private boolean emailVerified;

    @Builder.Default
    private Instant createdAt = Instant.now();

    @Builder.Default
    private Instant updatedAt = Instant.now();

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}

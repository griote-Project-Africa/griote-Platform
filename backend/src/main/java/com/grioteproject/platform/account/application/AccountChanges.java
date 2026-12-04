package com.grioteproject.platform.account.application;

import com.grioteproject.platform.account.domain.model.Role;

/** What an admin may edit on an account; a null field stays as it is. */
public record AccountChanges(String firstName, String lastName, String email, Role role, Boolean emailVerified) {
}

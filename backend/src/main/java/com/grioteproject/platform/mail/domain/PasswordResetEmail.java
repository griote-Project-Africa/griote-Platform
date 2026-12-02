package com.grioteproject.platform.mail.domain;

public record PasswordResetEmail(String to, String token) implements Email {
}

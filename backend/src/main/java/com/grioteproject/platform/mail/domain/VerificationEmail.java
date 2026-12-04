package com.grioteproject.platform.mail.domain;

public record VerificationEmail(String to, String firstName, String token) implements Email {
}

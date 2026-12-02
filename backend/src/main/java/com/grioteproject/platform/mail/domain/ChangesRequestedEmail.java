package com.grioteproject.platform.mail.domain;

/**
 * A reviewer asked the author to complete a depot instead of refusing it: tells them what is missing.
 * {@code path} is where the author finishes the file on the site.
 */
public record ChangesRequestedEmail(String to, String firstName, String title, String note, String path) implements Email {
}

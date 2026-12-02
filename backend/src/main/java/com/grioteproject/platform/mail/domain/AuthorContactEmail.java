package com.grioteproject.platform.mail.domain;

/**
 * A reader writes to a verified author through the platform. The author's address never leaves
 * it, but the sender's does, so the author can answer: the message says so.
 */
public record AuthorContactEmail(String to, String firstName, String senderName, String senderEmail, String message) implements Email {
}

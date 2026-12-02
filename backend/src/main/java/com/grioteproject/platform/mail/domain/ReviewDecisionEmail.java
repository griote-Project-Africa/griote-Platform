package com.grioteproject.platform.mail.domain;

/**
 * An admin approved or rejected a depot or an article: tells its author. {@code kind} is the
 * word for the content in French ("dépôt", "article"), {@code path} where it lives on the site.
 */
public record ReviewDecisionEmail(String to, String firstName, String kind, String title, boolean approved,
                                  String reason, String path) implements Email {
}

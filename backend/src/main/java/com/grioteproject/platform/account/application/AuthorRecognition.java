package com.grioteproject.platform.account.application;

/** What the review of a thesis asks of accounts once one is accepted. */
public interface AuthorRecognition {

    /** Makes the member a verified author. Idempotent, and never lowers an admin: true only if the role changed. */
    boolean recognise(Long accountId);
}

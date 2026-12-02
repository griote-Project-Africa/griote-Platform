package com.grioteproject.platform.account.application;

public interface EmailVerificationService {

    /** Issues a fresh link and mails it. */
    void send(AccountSummary account);

    /** Confirms the address the link was sent to; a used, unknown or expired link is refused. */
    void verify(String token);

    /**
     * Sends a new link when the address belongs to an unconfirmed account and none went out in
     * the last minute. Silent otherwise, so the endpoint cannot be used to learn who has an account.
     */
    void resend(String email);
}

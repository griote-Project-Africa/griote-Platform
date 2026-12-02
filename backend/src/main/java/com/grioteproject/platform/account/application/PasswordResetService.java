package com.grioteproject.platform.account.application;

public interface PasswordResetService {

    /** Mails a reset link when the address has an account; silent otherwise, so nobody can probe for members. */
    void request(String email);

    /** Sets a new password from a link, which then stops working; every session is signed out. */
    void reset(String token, String newPassword);
}

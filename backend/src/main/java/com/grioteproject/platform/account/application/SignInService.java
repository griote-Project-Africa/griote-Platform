package com.grioteproject.platform.account.application;

public interface SignInService {

    /** Checks the credentials and opens a session. Wrong credentials and unknown emails read the same. */
    Session login(Credentials credentials);

    /** Trades a refresh token for a new pair; the old one is spent. */
    Session refresh(String refreshToken);

    /** Ends the session of this refresh token, if it is still known. */
    void logout(String refreshToken);
}

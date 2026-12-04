package com.grioteproject.platform.account.application;

/** What a signed-in member does to their own account. */
public interface AccountSettingsService {

    /** Needs the current password; every other session is signed out. */
    void changePassword(Long accountId, String oldPassword, String newPassword);

    /** Changes the names; a null or blank one stays as it is. */
    void rename(Long accountId, String firstName, String lastName);

    /** Removes the account and what hangs from it; other modules clean up on the published event. */
    void deleteAccount(Long accountId);
}

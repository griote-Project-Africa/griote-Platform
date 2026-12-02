package com.grioteproject.platform.account.application;

/** What a signed-in member does to their own account. */
public interface AccountSettingsService {

    /** Needs the current password; every other session is signed out. */
    void changePassword(Long accountId, String oldPassword, String newPassword);

    /** Removes the account and what hangs from it; other modules clean up on the published event. */
    void deleteAccount(Long accountId);
}

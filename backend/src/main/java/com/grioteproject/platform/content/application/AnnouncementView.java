package com.grioteproject.platform.content.application;

import com.grioteproject.platform.account.application.AccountSummary;
import com.grioteproject.platform.content.domain.model.Announcement;

/** An announcement with its author resolved; the author is null once the admin's account is gone. */
public record AnnouncementView(Announcement announcement, AccountSummary author) {
}

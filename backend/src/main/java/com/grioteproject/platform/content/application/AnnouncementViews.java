package com.grioteproject.platform.content.application;

import com.grioteproject.platform.account.application.AccountDirectory;
import com.grioteproject.platform.account.application.AccountSummary;
import com.grioteproject.platform.content.domain.model.Announcement;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/** Puts the authors beside announcements, in one query whatever their number. */
class AnnouncementViews {

    private final AccountDirectory accounts;

    AnnouncementViews(AccountDirectory accounts) {
        this.accounts = accounts;
    }

    AnnouncementView of(Announcement announcement) {
        return ofAll(List.of(announcement)).get(0);
    }

    List<AnnouncementView> ofAll(List<Announcement> found) {
        Set<Long> authorIds = found.stream().map(Announcement::getAuthorId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, AccountSummary> authors = accounts.findAll(authorIds);
        return found.stream().map(announcement -> new AnnouncementView(announcement,
                announcement.getAuthorId() == null ? null : authors.get(announcement.getAuthorId()))).toList();
    }
}

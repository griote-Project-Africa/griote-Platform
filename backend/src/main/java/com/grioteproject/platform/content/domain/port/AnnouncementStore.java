package com.grioteproject.platform.content.domain.port;

import com.grioteproject.platform.content.domain.model.Announcement;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface AnnouncementStore {

    Optional<Announcement> findById(Long id);

    /** Every status, newest first: the back office list. */
    List<Announcement> findAll();

    /** Published ones, most recently published first. */
    List<Announcement> findPublished();

    Announcement save(Announcement announcement);

    /** Puts online, in one statement, every draft whose publication date has come. Returns how many. */
    int publishDue(Instant now);

    void delete(Long id);
}

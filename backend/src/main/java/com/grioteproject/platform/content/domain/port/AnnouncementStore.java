package com.grioteproject.platform.content.domain.port;

import com.grioteproject.platform.content.domain.model.Announcement;

import java.util.List;
import java.util.Optional;

public interface AnnouncementStore {

    Optional<Announcement> findById(Long id);

    /** Every status, newest first: the back office list. */
    List<Announcement> findAll();

    /** Published ones, most recently published first. */
    List<Announcement> findPublished();

    Announcement save(Announcement announcement);

    void delete(Long id);
}

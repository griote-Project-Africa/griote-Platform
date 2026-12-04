package com.grioteproject.platform.content.application;

import com.grioteproject.platform.content.domain.model.Announcement;
import com.grioteproject.platform.content.domain.port.AnnouncementStore;

import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/** An AnnouncementStore that keeps copies, like a database. */
public class InMemoryAnnouncementStore implements AnnouncementStore {

    private final Map<Long, Announcement> announcements = new LinkedHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    public boolean contains(Long id) {
        return announcements.containsKey(id);
    }

    public Announcement stored(Long id) {
        return findById(id).orElseThrow();
    }

    @Override
    public Optional<Announcement> findById(Long id) {
        return Optional.ofNullable(announcements.get(id)).map(a -> a.toBuilder().build());
    }

    @Override
    public List<Announcement> findAll() {
        return announcements.values().stream().sorted(Comparator.comparing(Announcement::getId).reversed())
                .map(a -> a.toBuilder().build()).toList();
    }

    @Override
    public List<Announcement> findPublished() {
        return announcements.values().stream().filter(Announcement::isPublished)
                .sorted(Comparator.comparing(Announcement::getPublishedAt, Comparator.nullsFirst(Comparator.<Instant>naturalOrder())).reversed())
                .map(a -> a.toBuilder().build()).toList();
    }

    @Override
    public Announcement save(Announcement announcement) {
        Announcement row = announcement.toBuilder().build();
        if (row.getId() == null) row.setId(ids.incrementAndGet());
        announcements.put(row.getId(), row);
        return row.toBuilder().build();
    }

    @Override
    public int publishDue(Instant now) {
        List<Announcement> due = announcements.values().stream()
                .filter(a -> a.getScheduledAt() != null && !a.getScheduledAt().isAfter(now)).toList();
        due.forEach(a -> a.publish(now));
        return due.size();
    }

    @Override
    public void delete(Long id) {
        announcements.remove(id);
    }
}

package com.grioteproject.platform.site.application;

import com.grioteproject.platform.shared.exception.BadRequestException;
import com.grioteproject.platform.site.domain.model.SiteEntry;
import com.grioteproject.platform.site.domain.port.SiteEntryStore;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SiteContentServiceImpl implements SiteContentService {

    private static final int MAX_CHANGES = 300;

    private final SiteEntryStore entries;
    private final Clock clock;

    public SiteContentServiceImpl(SiteEntryStore entries, Clock clock) {
        this.entries = entries;
        this.clock = clock;
    }

    @Override
    public Map<String, String> listEntries() {
        return entries.findAll();
    }

    @Override
    public Map<String, String> apply(SiteChanges changes, Long adminId) {
        if (changes.entries() == null || changes.entries().isEmpty()) {
            throw new BadRequestException("Aucune modification à enregistrer.");
        }
        if (changes.entries().size() > MAX_CHANGES) {
            throw new BadRequestException("Trop de modifications à la fois.");
        }
        // Everything is checked before anything is written: a refused field leaves the site as it was.
        List<SiteEntry> written = new ArrayList<>();
        List<String> reset = new ArrayList<>();
        changes.entries().forEach((key, value) -> {
            if (value == null) reset.add(SiteEntry.requireKey(key));
            else written.add(new SiteEntry(key, value));
        });
        if (!written.isEmpty()) entries.save(written, adminId, clock.instant());
        if (!reset.isEmpty()) entries.delete(reset);
        return entries.findAll();
    }
}

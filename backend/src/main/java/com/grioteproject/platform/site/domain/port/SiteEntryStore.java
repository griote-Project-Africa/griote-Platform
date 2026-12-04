package com.grioteproject.platform.site.domain.port;

import com.grioteproject.platform.site.domain.model.SiteEntry;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface SiteEntryStore {

    /** Every changed value, by key. */
    Map<String, String> findAll();

    /** Writes each entry, replacing the value a key already had; other keys are untouched. */
    void save(List<SiteEntry> entries, Long adminId, Instant now);

    void delete(Collection<String> keys);

    /** True when a value of the site mentions this address, alone or among others. */
    boolean mentions(String address);
}

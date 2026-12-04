package com.grioteproject.platform.site.application;

import com.grioteproject.platform.site.domain.model.SiteEntry;
import com.grioteproject.platform.site.domain.port.SiteEntryStore;

import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

class InMemorySiteEntryStore implements SiteEntryStore {

    private final Map<String, String> values = new LinkedHashMap<>();

    @Override
    public Map<String, String> findAll() {
        return new LinkedHashMap<>(values);
    }

    @Override
    public void save(List<SiteEntry> entries, Long adminId, Instant now) {
        entries.forEach(entry -> values.put(entry.key(), entry.value()));
    }

    @Override
    public void delete(Collection<String> keys) {
        keys.forEach(values::remove);
    }

    @Override
    public boolean mentions(String address) {
        return values.values().stream().anyMatch(value -> value.contains(address));
    }
}

package com.grioteproject.platform.site.infra.persistence;

import com.grioteproject.platform.site.domain.model.SiteEntry;
import com.grioteproject.platform.site.domain.port.SiteEntryStore;
import com.grioteproject.platform.support.PostgresIT;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class JdbcSiteEntryStoreIT extends PostgresIT {

    @Autowired
    private SiteEntryStore entries;

    @Test
    @DisplayName("entries are written, replaced key by key and deleted")
    void roundTrip() {
        entries.save(List.of(new SiteEntry("home.hero.title", "Bonjour"), new SiteEntry("footer.facebook.url", "")),
                null, Instant.now());
        entries.save(List.of(new SiteEntry("home.hero.title", "Bienvenue")), null, Instant.now());

        assertThat(entries.findAll()).containsEntry("home.hero.title", "Bienvenue").containsEntry("footer.facebook.url", "");

        entries.delete(List.of("home.hero.title", "never.written"));
        entries.delete(List.of());

        assertThat(entries.findAll()).containsOnlyKeys("footer.facebook.url");
    }

    @Test
    @DisplayName("an address is found alone or inside a list of pictures")
    void mentions() {
        entries.save(List.of(new SiteEntry("home.hero.photos", "hero\n/api/files/a.webp")), null, Instant.now());

        assertThat(entries.mentions("/api/files/a.webp")).isTrue();
        assertThat(entries.mentions("/api/files/b.webp")).isFalse();
    }
}

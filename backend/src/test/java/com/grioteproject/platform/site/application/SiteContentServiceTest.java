package com.grioteproject.platform.site.application;

import com.grioteproject.platform.shared.exception.BadRequestException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SiteContentServiceTest {

    private final InMemorySiteEntryStore store = new InMemorySiteEntryStore();
    private final SiteContentService site = new SiteContentServiceImpl(store, Clock.systemUTC());

    private static SiteChanges changes(String... pairs) {
        Map<String, String> entries = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2) entries.put(pairs[i], pairs[i + 1]);
        return new SiteChanges(entries);
    }

    @Test
    @DisplayName("a save writes the given keys, trimmed, and leaves the others alone")
    void writes() {
        site.apply(changes("home.hero.title", "  Bonjour  ", "footer.tagline", "Savoir"), 1L);

        Map<String, String> after = site.apply(changes("home.hero.title", "Bienvenue"), 1L);

        assertThat(after).containsEntry("home.hero.title", "Bienvenue").containsEntry("footer.tagline", "Savoir");
    }

    @Test
    @DisplayName("a null value brings the original back; an empty one is kept, to hide an element")
    void resetsAndHides() {
        site.apply(changes("home.hero.title", "Bonjour", "footer.facebook.url", "https://facebook.com/griote"), 1L);

        site.apply(changes("home.hero.title", null, "footer.facebook.url", ""), 1L);

        assertThat(store.findAll()).doesNotContainKey("home.hero.title").containsEntry("footer.facebook.url", "");
    }

    @Test
    @DisplayName("a refused field leaves the whole save unwritten")
    void allOrNothing() {
        assertThatThrownBy(() -> site.apply(changes("home.hero.title", "Bonjour", "footer.facebook.url", "javascript:alert(1)"), 1L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("https://");
        assertThat(store.findAll()).isEmpty();
    }

    @Test
    @DisplayName("keys, lengths and e-mail addresses are checked; an empty save is refused")
    void rules() {
        assertThatThrownBy(() -> site.apply(changes("Home Title", "x"), 1L)).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> site.apply(changes("a.b", "x".repeat(4001)), 1L)).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> site.apply(changes("footer.contact.email", "personne"), 1L)).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> site.apply(new SiteChanges(Map.of()), 1L)).isInstanceOf(BadRequestException.class);
    }
}

package com.grioteproject.platform.site.infra.persistence;

import com.grioteproject.platform.shared.paging.PageQuery;
import com.grioteproject.platform.shared.paging.Paged;
import com.grioteproject.platform.site.domain.model.MediaImage;
import com.grioteproject.platform.site.domain.port.MediaImageStore;
import com.grioteproject.platform.support.PostgresIT;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class JdbcMediaImageStoreIT extends PostgresIT {

    @Autowired
    private MediaImageStore images;

    private MediaImage keep(String name, String at) {
        return images.save(new MediaImage(null, "/api/files/" + name.hashCode() + ".webp", name, "image/webp", 12, null,
                Instant.parse(at)));
    }

    @Test
    @DisplayName("a picture round-trips, is renamed and deleted")
    void roundTrip() {
        MediaImage kept = keep("Campus", "2026-06-01T10:00:00Z");

        assertThat(images.findById(kept.id())).contains(kept);

        images.save(kept.renamed("Campus de Dakar"));
        assertThat(images.findById(kept.id()).orElseThrow().name()).isEqualTo("Campus de Dakar");

        images.delete(kept.id());
        assertThat(images.findById(kept.id())).isEmpty();
    }

    @Test
    @DisplayName("pages come newest first, search ignores case, and a page past the end keeps the total")
    void pages() {
        keep("Bibliothèque", "2026-06-01T10:00:00Z");
        keep("Campus de Dakar", "2026-06-02T10:00:00Z");
        keep("100% campus", "2026-06-03T10:00:00Z");

        Paged<MediaImage> first = images.findPage(null, new PageQuery(0, 2));
        assertThat(first.items()).extracting(MediaImage::name).containsExactly("100% campus", "Campus de Dakar");
        assertThat(first.total()).isEqualTo(3);

        assertThat(images.findPage("CAMPUS", new PageQuery(0, 10)).total()).isEqualTo(2);
        assertThat(images.findPage("100%", new PageQuery(0, 10)).items()).hasSize(1);
        assertThat(images.findPage(null, new PageQuery(9, 2)).total()).isEqualTo(3);
    }
}

package com.grioteproject.platform.site.application;

import com.grioteproject.platform.shared.exception.BadRequestException;
import com.grioteproject.platform.shared.exception.ConflictException;
import com.grioteproject.platform.shared.exception.NotFoundException;
import com.grioteproject.platform.shared.paging.PageQuery;
import com.grioteproject.platform.site.domain.model.MediaImage;
import com.grioteproject.platform.site.domain.model.SiteEntry;
import com.grioteproject.platform.storage.domain.Upload;
import com.grioteproject.platform.support.InMemoryStorage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MediaLibraryServiceTest {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 1};
    private static final byte[] WEBP = {'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P', 1};

    private final InMemoryMediaImageStore images = new InMemoryMediaImageStore();
    private final InMemorySiteEntryStore entries = new InMemorySiteEntryStore();
    private final InMemoryStorage storage = new InMemoryStorage();
    private final MediaLibraryService library = new MediaLibraryServiceImpl(images, entries, storage, Clock.systemUTC());

    private static Upload file(String name, byte[] content) {
        return new Upload(name, "image/png", content);
    }

    @Test
    @DisplayName("a picture is kept under the name of its file, with the type its bytes show")
    void upload() {
        MediaImage kept = library.upload(file("Remise des diplômes.png", WEBP), " ", 4L);

        assertThat(images.findById(kept.id()).orElseThrow()).satisfies(image -> {
            assertThat(image.name()).isEqualTo("Remise des diplômes");
            assertThat(image.contentType()).isEqualTo("image/webp");
            assertThat(image.url()).startsWith("/api/files/");
            assertThat(image.uploadedBy()).isEqualTo(4L);
        });
        assertThat(storage.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("what is not a picture is refused, whatever it calls itself, and nothing is stored")
    void refused() {
        assertThatThrownBy(() -> library.upload(file("page.png", "<svg onload=x>".getBytes()), null, 1L))
                .isInstanceOf(BadRequestException.class).hasMessageContaining("JPG");
        assertThatThrownBy(() -> library.upload(null, null, 1L)).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> library.upload(file("big.png", new byte[9 * 1024 * 1024]), null, 1L))
                .isInstanceOf(BadRequestException.class).hasMessageContaining("8 Mo");
        assertThat(storage.count()).isZero();
    }

    @Test
    @DisplayName("renaming is saved; deleting removes the row and the file")
    void renameAndDelete() {
        MediaImage kept = library.upload(file("a.png", PNG), "Ancien", 1L);

        library.rename(kept.id(), "Nouveau");
        assertThat(images.findById(kept.id()).orElseThrow().name()).isEqualTo("Nouveau");

        library.delete(kept.id());
        assertThat(images.findById(kept.id())).isEmpty();
        assertThat(storage.count()).isZero();
        assertThatThrownBy(() -> library.delete(kept.id())).isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("a picture shown on the site cannot be deleted")
    void inUse() {
        MediaImage kept = library.upload(file("a.png", PNG), null, 1L);
        entries.save(List.of(new SiteEntry("home.hero.photos", "hero\n" + kept.url())), 1L, Instant.now());

        assertThatThrownBy(() -> library.delete(kept.id())).isInstanceOf(ConflictException.class);

        assertThat(images.findById(kept.id())).isPresent();
        assertThat(storage.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("the library is searched by name and paged")
    void list() {
        library.upload(file("a.png", PNG), "Campus de Dakar", 1L);
        library.upload(file("b.png", PNG), "Bibliothèque", 1L);

        assertThat(library.list("  dakar ", new PageQuery(0, 10)).items()).extracting(MediaImage::name)
                .containsExactly("Campus de Dakar");
        assertThat(library.list("", new PageQuery(0, 1)).total()).isEqualTo(2);
    }
}

package com.grioteproject.platform.site.application;

import com.grioteproject.platform.shared.paging.PageQuery;
import com.grioteproject.platform.shared.paging.Paged;
import com.grioteproject.platform.site.domain.model.MediaImage;
import com.grioteproject.platform.site.domain.port.MediaImageStore;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

class InMemoryMediaImageStore implements MediaImageStore {

    private final Map<Long, MediaImage> images = new LinkedHashMap<>();
    private long sequence;

    @Override
    public MediaImage save(MediaImage image) {
        MediaImage stored = image.id() != null ? image : new MediaImage(++sequence, image.url(), image.name(),
                image.contentType(), image.sizeBytes(), image.uploadedBy(), image.createdAt());
        images.put(stored.id(), stored);
        return stored;
    }

    @Override
    public Optional<MediaImage> findById(Long id) {
        return Optional.ofNullable(images.get(id));
    }

    @Override
    public Paged<MediaImage> findPage(String search, PageQuery page) {
        List<MediaImage> found = images.values().stream()
                .filter(image -> search == null || image.name().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT)))
                .sorted(Comparator.comparing(MediaImage::id).reversed())
                .toList();
        List<MediaImage> items = found.stream().skip((long) page.page() * page.size()).limit(page.size()).toList();
        return new Paged<>(items, page.page(), page.size(), found.size());
    }

    @Override
    public void delete(Long id) {
        images.remove(id);
    }
}

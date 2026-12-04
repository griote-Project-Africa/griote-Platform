package com.grioteproject.platform.site.domain.port;

import com.grioteproject.platform.shared.paging.PageQuery;
import com.grioteproject.platform.shared.paging.Paged;
import com.grioteproject.platform.site.domain.model.MediaImage;

import java.util.Optional;

public interface MediaImageStore {

    /** Inserts a new picture, or saves the new name of a known one. Returns the stored copy. */
    MediaImage save(MediaImage image);

    Optional<MediaImage> findById(Long id);

    /** Newest first; a search keeps the pictures whose name contains it, in any case. */
    Paged<MediaImage> findPage(String search, PageQuery page);

    void delete(Long id);
}

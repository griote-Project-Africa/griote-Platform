package com.grioteproject.platform.site.application;

import com.grioteproject.platform.shared.paging.PageQuery;
import com.grioteproject.platform.shared.paging.Paged;
import com.grioteproject.platform.site.domain.model.MediaImage;
import com.grioteproject.platform.storage.domain.Upload;

/** The pictures the team keeps to use again, on the site or as a cover. */
public interface MediaLibraryService {

    Paged<MediaImage> list(String search, PageQuery page);

    /** Keeps a picture under the given name, or under the name of its file. */
    MediaImage upload(Upload upload, String name, Long adminId);

    MediaImage rename(Long id, String name);

    /** Refused while the site shows the picture. */
    void delete(Long id);
}

package com.grioteproject.platform.content.application;

import com.grioteproject.platform.shared.publication.Viewer;
import com.grioteproject.platform.storage.domain.Upload;

import java.util.List;

public interface ArticleService {

    /** Creates an article written by this member, with its cover. */
    ArticleView create(Long authorId, ArticleDraft draft, Upload cover);

    /** Author or admin. */
    ArticleView update(Viewer viewer, Long id, ArticleChanges changes, Upload cover);

    /** Author or admin; the cover goes with the article. */
    void delete(Viewer viewer, Long id);

    /** An article the viewer may see, or not found. Opening a published article counts one view. */
    ArticleView read(Viewer viewer, Long id);

    /** Visitors see what is published, authors their own work too, admins everything. */
    List<ArticleView> list(Viewer viewer, ArticleFilter filter);

    /** How many articles {@link #list} would return. */
    long count(Viewer viewer, ArticleFilter filter);

    /** Removes the covers of every article an account wrote, before the account and its rows go. */
    void discardWrittenBy(Long accountId);
}

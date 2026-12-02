package com.grioteproject.platform.content.domain.port;

import com.grioteproject.platform.content.domain.model.ArticleViewed;

/** What content tells the rest of the platform; who listens (analytics) is not its concern. */
public interface ContentEvents {

    void viewed(ArticleViewed event);
}

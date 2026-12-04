package com.grioteproject.platform.depot.domain.port;

import com.grioteproject.platform.depot.domain.model.DepotViewed;
import com.grioteproject.platform.depot.domain.model.DocumentDownloaded;
import com.grioteproject.platform.depot.domain.model.DocumentUploaded;

/** What depot tells the rest of the platform; who listens (analytics) is not its concern. */
public interface DepotEvents {

    void viewed(DepotViewed event);

    void downloaded(DocumentDownloaded event);

    void uploaded(DocumentUploaded event);
}

package com.grioteproject.platform.depot.application;

import com.grioteproject.platform.depot.domain.model.DepotDocument;
import com.grioteproject.platform.shared.publication.Viewer;
import com.grioteproject.platform.storage.domain.Upload;

import java.util.List;

/** The files of a depot, one at a time. */
public interface DepotDocumentService {

    /** Owner or admin. */
    DepotDocument add(Viewer viewer, Long depotId, Upload file);

    /** The documents of a depot the viewer may see, newest first. */
    DocumentList list(Viewer viewer, Long depotId);

    /** Owner or admin; the file leaves storage too. */
    void remove(Viewer viewer, Long depotId, Long documentId);

    /** Only a published depot can be downloaded from; counts one download on the document and the depot. */
    DocumentDownload download(Long depotId, Long documentId);
}

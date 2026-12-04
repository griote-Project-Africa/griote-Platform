package com.grioteproject.platform.depot.application;

import com.grioteproject.platform.depot.domain.model.Depot;
import com.grioteproject.platform.depot.domain.model.DepotDocument;
import com.grioteproject.platform.depot.domain.model.DocumentDownloaded;
import com.grioteproject.platform.depot.domain.model.DocumentUploaded;
import com.grioteproject.platform.depot.domain.port.DepotEvents;
import com.grioteproject.platform.depot.domain.port.DepotStore;
import com.grioteproject.platform.shared.exception.BadRequestException;
import com.grioteproject.platform.shared.exception.NotFoundException;
import com.grioteproject.platform.shared.publication.Viewer;
import com.grioteproject.platform.storage.domain.PrivateStorage;
import com.grioteproject.platform.storage.domain.StorageService;
import com.grioteproject.platform.storage.domain.Upload;

import java.util.Comparator;
import java.util.List;

public class DepotDocumentServiceImpl implements DepotDocumentService {
    private final DepotStore depots;
    private final PrivateStorage storage;
    private final DepotEvents events;
    private final DepotLookup lookup;
    private final DocumentFiles files;

    public DepotDocumentServiceImpl(DepotStore depots, PrivateStorage storage, DepotEvents events) {
        this.depots = depots;
        this.storage = storage;
        this.events = events;
        this.lookup = new DepotLookup(depots);
        this.files = new DocumentFiles(storage);
    }

    @Override
    public DepotDocument add(Viewer viewer, Long depotId, Upload file) {
        Depot depot = lookup.changeableBy(viewer, depotId);
        List<Upload> checked = files.checked(file == null ? List.of() : List.of(file));
        if (checked.isEmpty()) throw new BadRequestException("Aucun fichier n'a été envoyé.");
        DepotDocument stored = files.store(depotId, viewer.accountId(), checked.get(0));
        try {
            DepotDocument saved = depots.addDocument(stored);
            depots.save(depot);
            events.uploaded(new DocumentUploaded(depotId, saved.getId(), viewer.accountId()));
            return saved;
        } catch (RuntimeException failed) {
            files.discard(List.of(stored));
            throw failed;
        }
    }

    @Override
    public DocumentList list(Viewer viewer, Long depotId) {
        Depot depot = lookup.visibleTo(viewer, depotId);
        return new DocumentList(depot.isPublished(), depot.getDocuments().stream()
                .sorted(Comparator.comparing(DepotDocument::getCreatedAt).thenComparing(DepotDocument::getId).reversed())
                .toList());
    }

    @Override
    public void remove(Viewer viewer, Long depotId, Long documentId) {
        Depot depot = lookup.changeableBy(viewer, depotId);
        DepotDocument document = depots.findDocument(depotId, documentId)
                .orElseThrow(() -> new NotFoundException("Document", "id", documentId));
        depots.removeDocument(documentId);
        depots.save(depot);
        files.discard(List.of(document));
    }

    @Override
    public DocumentDownload download(Viewer viewer, Long depotId, Long documentId) {
        // Not found rather than forbidden: what the viewer may not see does not exist for them.
        Depot depot = lookup.visibleTo(viewer, depotId);
        DepotDocument document = depots.findDocument(depotId, documentId)
                .orElseThrow(() -> new NotFoundException("Document", "id", documentId));
        StorageService.StoredObject stored = storage.read(document.getStorageKey())
                .orElseThrow(() -> new NotFoundException("Fichier", "clé", document.getStorageKey()));
        if (depot.isPublished() && !viewer.isOwner(depot.getOwnerId())) {
            depots.incrementDownloads(depotId, documentId);
            events.downloaded(new DocumentDownloaded(depotId, documentId));
        }
        return new DocumentDownload(document.getFilename(),
                stored.contentType() != null ? stored.contentType() : document.getFileType(), stored.size(), stored.content());
    }
}

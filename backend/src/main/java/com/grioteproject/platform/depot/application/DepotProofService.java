package com.grioteproject.platform.depot.application;

import com.grioteproject.platform.depot.domain.model.DepotProof;
import com.grioteproject.platform.depot.domain.model.ProofKind;
import com.grioteproject.platform.shared.publication.Viewer;
import com.grioteproject.platform.storage.domain.Upload;

import java.util.List;

/**
 * The proofs of a depot: given by its owner while the thesis is theirs to finish, read by the owner and
 * by admins only. Anyone else is told the depot does not exist.
 */
public interface DepotProofService {

    /** Owner only, while the depot is a draft or was rejected; {@code consent} is the owner's agreement to the processing. */
    DepotProof add(Viewer viewer, Long depotId, ProofKind kind, Upload file, boolean consent);

    List<DepotProof> list(Viewer viewer, Long depotId);

    /** Owner only, under the same conditions as {@link #add}. */
    void remove(Viewer viewer, Long depotId, Long proofId);

    /** Owner or admin: the file itself. */
    ProofDownload requireDownload(Viewer viewer, Long depotId, Long proofId);

    /** For the platform itself, not a user: deletes every proof of the depot, rows and private files. */
    void discardAll(Long depotId);
}

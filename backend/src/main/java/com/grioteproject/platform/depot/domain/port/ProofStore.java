package com.grioteproject.platform.depot.domain.port;

import com.grioteproject.platform.depot.domain.model.DepotProof;

import java.util.List;
import java.util.Optional;

public interface ProofStore {

    DepotProof add(DepotProof proof);

    /** Oldest first: the order they were given in. */
    List<DepotProof> findByDepot(Long depotId);

    Optional<DepotProof> find(Long depotId, Long proofId);

    void remove(Long proofId);
}

package com.grioteproject.platform.depot.domain.port;

import com.grioteproject.platform.depot.domain.model.DepotProof;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ProofStore {

    DepotProof add(DepotProof proof);

    /** Oldest first: the order they were given in. */
    List<DepotProof> findByDepot(Long depotId);

    Optional<DepotProof> find(Long depotId, Long proofId);

    void remove(Long proofId);

    /**
     * Depots that still hold proofs although their review ended before {@code cutoff}: published, refused or
     * archived. A depot waiting for review or for a completion keeps its proofs whatever its age.
     */
    List<Long> findDepotsDecidedBefore(Instant cutoff);
}

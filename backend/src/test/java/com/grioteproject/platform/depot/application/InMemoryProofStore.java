package com.grioteproject.platform.depot.application;

import com.grioteproject.platform.depot.domain.model.DepotProof;
import com.grioteproject.platform.depot.domain.port.ProofStore;

import com.grioteproject.platform.shared.publication.ReviewStatus;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/** A ProofStore that keeps copies, like a database. */
public class InMemoryProofStore implements ProofStore {

    private final InMemoryDepotStore depots;

    public InMemoryProofStore(InMemoryDepotStore depots) {
        this.depots = depots;
    }


    private final Map<Long, DepotProof> proofs = new LinkedHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    public int count() {
        return proofs.size();
    }

    @Override
    public DepotProof add(DepotProof proof) {
        DepotProof row = proof.toBuilder().id(ids.incrementAndGet()).build();
        proofs.put(row.getId(), row);
        return row.toBuilder().build();
    }

    @Override
    public List<DepotProof> findByDepot(Long depotId) {
        return new ArrayList<>(proofs.values().stream().filter(proof -> proof.getDepotId().equals(depotId))
                .map(proof -> proof.toBuilder().build()).toList());
    }

    @Override
    public Optional<DepotProof> find(Long depotId, Long proofId) {
        return Optional.ofNullable(proofs.get(proofId)).filter(proof -> proof.getDepotId().equals(depotId))
                .map(proof -> proof.toBuilder().build());
    }

    @Override
    public void remove(Long proofId) {
        proofs.remove(proofId);
    }

    @Override
    public List<Long> findDepotsDecidedBefore(Instant cutoff) {
        return proofs.values().stream().map(DepotProof::getDepotId).distinct().filter(depotId -> {
            var depot = depots.stored(depotId);
            ReviewStatus status = depot.getReview().status();
            boolean over = status == ReviewStatus.PUBLISHED || status == ReviewStatus.REJECTED || status == ReviewStatus.ARCHIVED;
            return over && depot.getVerification().decided() && depot.getVerification().reviewedAt().isBefore(cutoff);
        }).sorted().toList();
    }
}

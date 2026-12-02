package com.grioteproject.platform.depot.application;

import com.grioteproject.platform.depot.domain.port.ProofStore;

import java.time.Clock;
import java.time.Duration;
import java.util.List;

public class ProofRetentionImpl implements ProofRetention {
    private final ProofStore proofs;
    private final DepotProofService depotProofs;
    private final Clock clock;

    public ProofRetentionImpl(ProofStore proofs, DepotProofService depotProofs, Clock clock) {
        this.proofs = proofs;
        this.depotProofs = depotProofs;
        this.clock = clock;
    }

    @Override
    public int purgeDecidedMoreThan(int days) {
        List<Long> due = proofs.findDepotsDecidedBefore(clock.instant().minus(Duration.ofDays(days)));
        due.forEach(depotProofs::discardAll);
        return due.size();
    }
}

package com.grioteproject.platform.depot.application;

/** How long proofs are kept: only until the review that needed them is over, and a little after. */
public interface ProofRetention {

    /** Deletes the proofs of every depot whose review ended more than {@code days} days ago; returns how many depots. */
    int purgeDecidedMoreThan(int days);
}

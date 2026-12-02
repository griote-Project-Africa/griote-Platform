package com.grioteproject.platform.depot.domain.model;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * What a depositor must have proved before a review. A member nobody has vouched for yet proves who
 * they are, that they studied there and that the thesis is theirs; a verified author has done the
 * first two once and only proves the third for each new thesis.
 */
public final class ProofRequirements {

    private ProofRequirements() {
    }

    public static List<ProofKind> requiredFor(boolean verifiedAuthor) {
        return verifiedAuthor ? List.of(ProofKind.WORK) : Arrays.asList(ProofKind.values());
    }

    /** The French labels of the required proofs not given yet, in the order of the form. */
    public static List<String> missing(boolean verifiedAuthor, Collection<DepotProof> given) {
        return requiredFor(verifiedAuthor).stream()
                .filter(kind -> given.stream().noneMatch(proof -> proof.getKind() == kind))
                .map(ProofKind::label).toList();
    }
}

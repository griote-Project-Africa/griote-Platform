package com.grioteproject.platform.depot.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ProofRequirementsTest {

    private static DepotProof proof(ProofKind kind) {
        return DepotProof.builder().kind(kind).build();
    }

    @Test
    @DisplayName("a member nobody has vouched for proves who they are, that they studied there and that the thesis is theirs")
    void aNewMemberNeedsEverything() {
        assertThat(ProofRequirements.missing(false, List.of())).containsExactly("une pièce d'identité",
                "un justificatif de scolarité", "une preuve de la soutenance");
        assertThat(ProofRequirements.missing(false, List.of(proof(ProofKind.IDENTITY), proof(ProofKind.WORK))))
                .containsExactly("un justificatif de scolarité");
    }

    @Test
    @DisplayName("a verified author only proves the soutenance of each new thesis")
    void aVerifiedAuthorNeedsTheWorkOnly() {
        assertThat(ProofRequirements.missing(true, List.of())).containsExactly("une preuve de la soutenance");
        assertThat(ProofRequirements.missing(true, List.of(proof(ProofKind.WORK)))).isEmpty();
    }

    @Test
    @DisplayName("several files of one kind count once, and nothing is missing once every kind is there")
    void everyKindGivenIsEnough() {
        List<DepotProof> given = List.of(proof(ProofKind.IDENTITY), proof(ProofKind.IDENTITY), proof(ProofKind.ENROLMENT),
                proof(ProofKind.WORK));

        assertThat(ProofRequirements.missing(false, given)).isEmpty();
    }
}

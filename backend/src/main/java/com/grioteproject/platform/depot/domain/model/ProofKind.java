package com.grioteproject.platform.depot.domain.model;

/** What a proof establishes: who the depositor is, that they studied there, or that the thesis is theirs. */
public enum ProofKind {
    IDENTITY("une pièce d'identité"),
    ENROLMENT("un justificatif de scolarité"),
    WORK("une preuve de la soutenance");

    private final String label;

    ProofKind(String label) {
        this.label = label;
    }

    /** What the member is asked for, in French, after "il manque". */
    public String label() {
        return label;
    }
}

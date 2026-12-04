package com.grioteproject.platform.depot.domain.model;

import java.time.Instant;

/**
 * What a reviewer confirmed before deciding, and who they are: the lasting trace of a verification, kept
 * after the proof files are gone. A depot nobody has decided on yet has {@link #none()}.
 */
public record Verification(Long reviewedBy, Instant reviewedAt, boolean identityChecked, boolean proofsChecked,
                           boolean originalityChecked) {

    public static Verification none() {
        return new Verification(null, null, false, false, false);
    }

    public boolean decided() {
        return reviewedAt != null;
    }
}

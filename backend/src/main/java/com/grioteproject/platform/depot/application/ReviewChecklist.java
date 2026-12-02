package com.grioteproject.platform.depot.application;

import java.util.ArrayList;
import java.util.List;

/**
 * What the reviewer confirms having checked before publishing: that the depositor is who they say, that
 * the proofs hold, and that the thesis is original. A verified author's identity was checked once already.
 */
public record ReviewChecklist(boolean identityChecked, boolean proofsChecked, boolean originalityChecked) {

    public static ReviewChecklist none() {
        return new ReviewChecklist(false, false, false);
    }

    /** French labels of the checks still to confirm, in the order of the screen. */
    public List<String> unconfirmed(boolean ownerVerified) {
        List<String> missing = new ArrayList<>();
        if (!ownerVerified && !identityChecked) missing.add("l'identité du déposant");
        if (!proofsChecked) missing.add("les justificatifs");
        if (!originalityChecked) missing.add("l'originalité du mémoire");
        return missing;
    }
}

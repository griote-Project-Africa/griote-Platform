package com.grioteproject.platform.depot.api.dto;

import com.grioteproject.platform.depot.application.ReviewChecklist;

import com.fasterxml.jackson.annotation.JsonProperty;

/** What the reviewer ticked on the verification screen; a missing field counts as not checked. */
public record ChecklistRequest(
        @JsonProperty("identity_checked") boolean identityChecked,
        @JsonProperty("proofs_checked") boolean proofsChecked,
        @JsonProperty("originality_checked") boolean originalityChecked) {

    public ReviewChecklist toChecklist() {
        return new ReviewChecklist(identityChecked, proofsChecked, originalityChecked);
    }
}

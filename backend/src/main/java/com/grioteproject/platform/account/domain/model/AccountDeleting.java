package com.grioteproject.platform.account.domain.model;

/** Published before the account row goes, so other modules can discard the files they hold for it. */
public record AccountDeleting(Long accountId) {
}

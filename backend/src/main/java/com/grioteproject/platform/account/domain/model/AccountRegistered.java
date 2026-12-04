package com.grioteproject.platform.account.domain.model;

/** A person just signed up: the member module opens their profile from {@code profile}. */
public record AccountRegistered(Long accountId, ProfileSeed profile) {
}

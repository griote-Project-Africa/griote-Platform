package com.grioteproject.platform.account.application;

import com.grioteproject.platform.account.domain.model.ProfileSeed;

/** What a visitor gives to sign up. There is no role: every new account is a plain member. */
public record Registration(String email, String password, String firstName, String lastName, ProfileSeed profile) {
}

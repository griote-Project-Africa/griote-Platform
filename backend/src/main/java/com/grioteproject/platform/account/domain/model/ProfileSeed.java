package com.grioteproject.platform.account.domain.model;

import java.time.LocalDate;

/** The optional profile details given at sign-up; the member module keeps them. */
public record ProfileSeed(String country, LocalDate dateOfBirth, String bio,
                          String linkedinUrl, String githubUrl, String websiteUrl) {

    public static ProfileSeed empty() {
        return new ProfileSeed(null, null, null, null, null, null);
    }
}

package com.grioteproject.platform.member.domain.model;

import java.time.LocalDate;

/**
 * What a member (or an admin on their behalf) may change on a profile. A null field stays as it
 * is; a blank text clears it.
 */
public record ProfileChanges(String bio, LocalDate dateOfBirth, String linkedinUrl, String githubUrl,
                             String websiteUrl, String country) {

    public static ProfileChanges none() {
        return new ProfileChanges(null, null, null, null, null, null);
    }
}

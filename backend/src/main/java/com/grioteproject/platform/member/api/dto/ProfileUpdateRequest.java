package com.grioteproject.platform.member.api.dto;

import com.grioteproject.platform.member.domain.model.ProfileChanges;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** The profile form. Absent fields stay as they are; an empty text clears the field. */
public record ProfileUpdateRequest(
        @JsonProperty("first_name") @Size(max = 100) String firstName,
        @JsonProperty("last_name") @Size(max = 100) String lastName,
        @Size(max = 5000) String bio,
        @JsonProperty("date_of_birth") LocalDate dateOfBirth,
        @JsonProperty("linkedin_url") @Size(max = 1000) String linkedinUrl,
        @JsonProperty("github_url") @Size(max = 1000) String githubUrl,
        @JsonProperty("website_url") @Size(max = 1000) String websiteUrl,
        @Size(max = 100) String country) {

    public ProfileChanges toChanges() {
        return new ProfileChanges(bio, dateOfBirth, linkedinUrl, githubUrl, websiteUrl, country);
    }
}

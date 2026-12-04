package com.grioteproject.platform.member.api.dto;

import com.grioteproject.platform.account.domain.model.Role;
import com.grioteproject.platform.member.application.MemberChanges;
import com.grioteproject.platform.member.domain.model.ProfileChanges;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** What the back office may edit on a member. Anything not listed here is ignored. */
public record AdminUserRequest(
        @JsonProperty("first_name") @Size(max = 100) String firstName,
        @JsonProperty("last_name") @Size(max = 100) String lastName,
        @Email @Size(max = 255) String email,
        Role role,
        @JsonProperty("is_email_verified") @JsonAlias("email_verified") Boolean emailVerified,
        @Size(max = 5000) String bio,
        @JsonProperty("date_of_birth") LocalDate dateOfBirth,
        @JsonProperty("linkedin_url") @Size(max = 1000) String linkedinUrl,
        @JsonProperty("github_url") @Size(max = 1000) String githubUrl,
        @JsonProperty("website_url") @Size(max = 1000) String websiteUrl,
        @Size(max = 100) String country) {

    public MemberChanges toChanges() {
        return new MemberChanges(firstName, lastName, email, role, emailVerified,
                new ProfileChanges(bio, dateOfBirth, linkedinUrl, githubUrl, websiteUrl, country));
    }
}

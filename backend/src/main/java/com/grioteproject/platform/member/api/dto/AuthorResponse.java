package com.grioteproject.platform.member.api.dto;

import com.grioteproject.platform.member.application.MemberView;
import com.grioteproject.platform.storage.domain.StoredFiles;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/**
 * What anyone may read of a verified author. Written field by field on purpose: the email, the
 * birth date and the account's role are not here and must not slip in with a shared mapper.
 */
public record AuthorResponse(
        @JsonProperty("user_id") Long userId,
        @JsonProperty("first_name") String firstName,
        @JsonProperty("last_name") String lastName,
        String bio,
        String country,
        @JsonProperty("linkedin_url") String linkedinUrl,
        @JsonProperty("github_url") String githubUrl,
        @JsonProperty("website_url") String websiteUrl,
        @JsonProperty("profile_picture") String profilePicture,
        boolean contactable,
        @JsonProperty("verified_author") boolean verifiedAuthor,
        @JsonProperty("member_since") Instant memberSince) {

    public static AuthorResponse of(MemberView view) {
        var account = view.account();
        var profile = view.profile();
        return new AuthorResponse(account.id(), account.firstName(), account.lastName(), profile.getBio(), profile.getCountry(),
                profile.getLinkedinUrl(), profile.getGithubUrl(), profile.getWebsiteUrl(),
                StoredFiles.publicPath(profile.getPictureKey()), profile.isContactable(), true, account.createdAt());
    }
}

package com.grioteproject.platform.member.api.dto;

/** The answer to a picture upload or removal: the profile as it is now, under {@code user}. */
public record MemberPictureResponse(MemberResponse user) {
}

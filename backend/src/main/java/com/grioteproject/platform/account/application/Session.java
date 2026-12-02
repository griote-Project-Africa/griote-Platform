package com.grioteproject.platform.account.application;

/** The outcome of a sign-in or a refresh: who, the bearer token, and the refresh token for the cookie. */
public record Session(AccountSummary account, String accessToken, String refreshToken) {
}

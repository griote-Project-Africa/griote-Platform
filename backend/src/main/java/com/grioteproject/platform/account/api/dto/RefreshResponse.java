package com.grioteproject.platform.account.api.dto;

import com.grioteproject.platform.account.application.Session;

public record RefreshResponse(String accessToken, UserResponse user) {

    public static RefreshResponse of(Session session) {
        return new RefreshResponse(session.accessToken(), UserResponse.of(session.account()));
    }
}

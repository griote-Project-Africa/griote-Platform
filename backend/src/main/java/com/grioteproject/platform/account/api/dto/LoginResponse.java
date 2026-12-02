package com.grioteproject.platform.account.api.dto;

import com.grioteproject.platform.account.application.Session;
import com.grioteproject.platform.account.domain.model.Role;

public record LoginResponse(String accessToken, UserResponse user, boolean requiresInterfaceSelection) {

    public static LoginResponse of(Session session) {
        return new LoginResponse(session.accessToken(), UserResponse.of(session.account()),
                session.account().role() == Role.ADMIN);
    }
}

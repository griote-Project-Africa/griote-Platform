package com.grioteproject.platform.mail.infra;

import com.grioteproject.platform.mail.domain.Email;

/** Turns one kind of email into what is sent. One Spring bean per kind, found by {@link #type()}. */
public interface EmailTemplate<T extends Email> {

    Class<T> type();

    RenderedEmail render(T email);
}

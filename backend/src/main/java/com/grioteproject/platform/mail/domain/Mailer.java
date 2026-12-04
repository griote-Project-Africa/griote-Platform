package com.grioteproject.platform.mail.domain;

public interface Mailer {

    void send(Email email);

    /** The HTML the recipient would see, for previews. */
    String previewHtml(Email email);
}

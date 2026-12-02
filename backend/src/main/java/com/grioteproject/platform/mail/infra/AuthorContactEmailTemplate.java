package com.grioteproject.platform.mail.infra;

import com.grioteproject.platform.mail.domain.AuthorContactEmail;

import org.springframework.stereotype.Component;

@Component
public class AuthorContactEmailTemplate implements EmailTemplate<AuthorContactEmail> {
    private final EmailLayout layout;

    public AuthorContactEmailTemplate(EmailLayout layout) {
        this.layout = layout;
    }

    @Override
    public Class<AuthorContactEmail> type() {
        return AuthorContactEmail.class;
    }

    @Override
    public RenderedEmail render(AuthorContactEmail email) {
        String name = email.firstName() == null ? "" : email.firstName().trim();
        String greeting = name.isEmpty() ? "Bonjour," : "Bonjour " + layout.escapeHtml(name) + ",";
        String sender = layout.escapeHtml(email.senderName()) + " (" + layout.escapeHtml(email.senderEmail()) + ")";
        String message = layout.escapeHtml(email.message()).replace("\n", "<br>");
        String body = layout.heading("Un lecteur vous écrit")
                + layout.paragraph(greeting)
                + layout.paragraph(sender + " a lu votre mémoire sur la plateforme et vous écrit :")
                + layout.paragraph("« " + message + " »")
                + layout.paragraph("Pour répondre, écrivez directement à cette adresse : "
                        + layout.escapeHtml(email.senderEmail()) + ". Votre adresse ne lui a pas été communiquée.");
        return layout.email("Un lecteur vous écrit – Fondation Griote", "Un lecteur vous écrit", body,
                "Vous recevez cet email parce que votre profil d'auteur accepte les messages. Vous pouvez le désactiver depuis votre profil.");
    }
}

package com.grioteproject.platform.mail.infra;

import com.grioteproject.platform.mail.domain.ChangesRequestedEmail;

import org.springframework.stereotype.Component;

@Component
public class ChangesRequestedEmailTemplate implements EmailTemplate<ChangesRequestedEmail> {
    private final EmailLayout layout;

    public ChangesRequestedEmailTemplate(EmailLayout layout) {
        this.layout = layout;
    }

    @Override
    public Class<ChangesRequestedEmail> type() {
        return ChangesRequestedEmail.class;
    }

    @Override
    public RenderedEmail render(ChangesRequestedEmail email) {
        String name = email.firstName() == null ? "" : email.firstName().trim();
        String greeting = name.isEmpty() ? "Bonjour," : "Bonjour " + layout.escapeHtml(name) + ",";
        String link = layout.url(email.path());
        String subject = "Votre mémoire doit être complété – Fondation Griote";
        String body = layout.heading("Votre mémoire doit être complété")
                + layout.paragraph(greeting)
                + layout.paragraph("L'équipe a examiné « " + layout.escapeHtml(email.title())
                        + " » et a besoin d'un complément avant de pouvoir le valider.")
                + layout.paragraph("<strong>À compléter :</strong> " + layout.escapeHtml(email.note()))
                + layout.button("Compléter mon mémoire", link)
                + layout.fallbackLink("Si le bouton ne fonctionne pas, ouvrez ce lien :", link);
        return layout.email(subject, "Votre mémoire doit être complété", body,
                "Vous recevez cet email parce que vous avez soumis un mémoire sur la plateforme de la Fondation Griote.");
    }
}

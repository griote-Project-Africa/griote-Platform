package com.grioteproject.platform.mail.infra;

import com.grioteproject.platform.mail.domain.VerificationEmail;

import org.springframework.stereotype.Component;

@Component
public class VerificationEmailTemplate implements EmailTemplate<VerificationEmail> {
    private final EmailLayout layout;

    public VerificationEmailTemplate(EmailLayout layout) {
        this.layout = layout;
    }

    @Override
    public Class<VerificationEmail> type() {
        return VerificationEmail.class;
    }

    @Override
    public RenderedEmail render(VerificationEmail email) {
        String link = layout.url("/verify-email?token=" + email.token());
        String name = email.firstName() == null ? "" : email.firstName().trim();
        String greeting = name.isEmpty() ? "Bonjour," : "Bonjour " + layout.escapeHtml(name) + ",";
        String body = layout.heading("Confirmez votre adresse email")
                + layout.paragraph(greeting)
                + layout.paragraph("Pour activer votre compte sur la plateforme de la Fondation Griote, confirmez votre adresse en cliquant sur le bouton ci-dessous.")
                + layout.button("Confirmer mon adresse", link)
                + layout.paragraph("<span style=\"font-size:14px;color:#6b7b99;\">Ce lien expire dans 24 heures.</span>")
                + layout.fallbackLink("Si le bouton ne fonctionne pas, ouvrez ce lien :", link);
        return layout.email("Confirmez votre adresse email – Fondation Griote", "Confirmez votre adresse email", body,
                "Vous recevez cet email parce qu'un compte a été créé avec cette adresse. Si ce n'est pas vous, ignorez simplement ce message.");
    }
}

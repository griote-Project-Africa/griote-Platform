package com.grioteproject.platform.mail.infra;

import com.grioteproject.platform.mail.domain.PasswordResetEmail;

import org.springframework.stereotype.Component;

@Component
public class PasswordResetEmailTemplate implements EmailTemplate<PasswordResetEmail> {
    private final EmailLayout layout;

    public PasswordResetEmailTemplate(EmailLayout layout) {
        this.layout = layout;
    }

    @Override
    public Class<PasswordResetEmail> type() {
        return PasswordResetEmail.class;
    }

    @Override
    public RenderedEmail render(PasswordResetEmail email) {
        String link = layout.url("/reset-password?token=" + email.token());
        String body = layout.heading("Réinitialisez votre mot de passe")
                + layout.paragraph("Vous avez demandé à changer le mot de passe de votre compte. Choisissez-en un nouveau avec le bouton ci-dessous.")
                + layout.button("Choisir un nouveau mot de passe", link)
                + layout.paragraph("<span style=\"font-size:14px;color:#6b7b99;\">Ce lien expire dans 30 minutes.</span>")
                + layout.fallbackLink("Si le bouton ne fonctionne pas, ouvrez ce lien :", link);
        return layout.email("Réinitialisez votre mot de passe – Fondation Griote", "Réinitialisez votre mot de passe", body,
                "Vous recevez cet email parce qu'une réinitialisation a été demandée pour cette adresse. Si ce n'est pas vous, ignorez ce message : votre mot de passe ne change pas.");
    }
}

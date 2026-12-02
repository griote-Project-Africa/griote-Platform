package com.grioteproject.platform.mail.infra;

import com.grioteproject.platform.mail.domain.ReviewDecisionEmail;

import org.springframework.stereotype.Component;

@Component
public class ReviewDecisionEmailTemplate implements EmailTemplate<ReviewDecisionEmail> {
    private final EmailLayout layout;

    public ReviewDecisionEmailTemplate(EmailLayout layout) {
        this.layout = layout;
    }

    @Override
    public Class<ReviewDecisionEmail> type() {
        return ReviewDecisionEmail.class;
    }

    @Override
    public RenderedEmail render(ReviewDecisionEmail email) {
        String title = layout.escapeHtml(email.title());
        String name = email.firstName() == null ? "" : email.firstName().trim();
        String greeting = name.isEmpty() ? "Bonjour," : "Bonjour " + layout.escapeHtml(name) + ",";
        String link = layout.url(email.path());
        String body;
        String subject;
        if (email.approved()) {
            subject = "Votre " + email.kind() + " est publié – Fondation Griote";
            body = layout.heading("Votre " + email.kind() + " est publié")
                    + layout.paragraph(greeting)
                    + layout.paragraph("Bonne nouvelle : « " + title + " » a été validé par l'équipe et est désormais visible par tous.")
                    + layout.button("Voir la publication", link)
                    + layout.fallbackLink("Si le bouton ne fonctionne pas, ouvrez ce lien :", link);
        } else {
            subject = "Votre " + email.kind() + " n'a pas été retenu – Fondation Griote";
            String reason = email.reason() == null || email.reason().isBlank()
                    ? "" : layout.paragraph("<strong>Motif :</strong> " + layout.escapeHtml(email.reason()));
            body = layout.heading("Votre " + email.kind() + " n'a pas été retenu")
                    + layout.paragraph(greeting)
                    + layout.paragraph("« " + title + " » n'a pas été validé par l'équipe. Vous pouvez le modifier puis le soumettre à nouveau.")
                    + reason
                    + layout.button("Modifier mon contenu", link);
        }
        return layout.email(subject, subject.replace(" – Fondation Griote", ""), body,
                "Vous recevez cet email parce que vous avez soumis un contenu sur la plateforme de la Fondation Griote.");
    }
}

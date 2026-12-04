package com.grioteproject.platform.mail.infra;

import com.grioteproject.platform.mail.domain.AuthorContactEmail;
import com.grioteproject.platform.mail.domain.ChangesRequestedEmail;
import com.grioteproject.platform.mail.domain.Email;
import com.grioteproject.platform.mail.domain.PasswordResetEmail;
import com.grioteproject.platform.mail.domain.VerificationEmail;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmailTemplatesTest {

    private final EmailLayout layout = new EmailLayout("https://griote.org/");
    private final EmailTemplates templates = new EmailTemplates(List.of(
            new VerificationEmailTemplate(layout),
            new PasswordResetEmailTemplate(layout),
            new ChangesRequestedEmailTemplate(layout),
            new AuthorContactEmailTemplate(layout)));

    @Test
    @DisplayName("the verification email links to the verification page with its token, and escapes the name")
    void verificationLink() {
        RenderedEmail rendered = templates.render(new VerificationEmail("awa@example.com", "<Awa>", "abc"));

        assertThat(rendered.html())
                .contains("href=\"https://griote.org/verify-email?token=abc\"")
                .contains("Bonjour &lt;Awa&gt;,");
    }

    @Test
    @DisplayName("the text part says the same thing, with the link spelled out and no markup")
    void textPart() {
        String text = templates.render(new VerificationEmail("awa@example.com", "Awa", "abc")).text();

        assertThat(text)
                .startsWith("Confirmez votre adresse email")
                .contains("Bonjour Awa,")
                .contains("Confirmer mon adresse : https://griote.org/verify-email?token=abc")
                .contains("Ce lien expire dans 24 heures.")
                .contains("\n--\nVous recevez cet email")
                .doesNotContain("<", "&nbsp;", "\n\n\n");
    }

    @Test
    @DisplayName("the reset email links to the reset page with its token")
    void resetLink() {
        assertThat(templates.render(new PasswordResetEmail("awa@example.com", "xyz")).html())
                .contains("href=\"https://griote.org/reset-password?token=xyz\"");
    }

    @Test
    @DisplayName("the changes-requested email says what to complete, escaped, and links to the thesis")
    void changesRequested() {
        RenderedEmail rendered = templates.render(new ChangesRequestedEmail("awa@example.com", "Awa", "Mon <mémoire>",
                "Joignez la page de garde <signée>", "/depots/5"));

        assertThat(rendered.html())
                .contains("Mon &lt;mémoire&gt;")
                .contains("Joignez la page de garde &lt;signée&gt;")
                .contains("href=\"https://griote.org/depots/5\"");
        assertThat(rendered.text()).contains("À compléter : Joignez la page de garde <signée>").doesNotContain("&lt;");
    }

    @Test
    @DisplayName("the author contact email shows the message and the sender's address, escaped, and says the author's address stays private")
    void authorContact() {
        RenderedEmail rendered = templates.render(new AuthorContactEmail("author@example.com", "Awa", "Paul <Z>",
                "paul@example.com", "Bonjour,\nPuis-je vous poser une <question> ?"));

        assertThat(rendered.html())
                .contains("Paul &lt;Z&gt; (paul@example.com)")
                .contains("Bonjour,<br>Puis-je vous poser une &lt;question&gt; ?")
                .contains("Votre adresse ne lui a pas été communiquée");
        assertThat(rendered.text()).contains("paul@example.com").doesNotContain("&lt;");
    }

    @Test
    @DisplayName("an email kind without a template fails loudly instead of sending nothing")
    void unknownKind() {
        record Unknown(String to) implements Email {
        }

        assertThatThrownBy(() -> templates.render(new Unknown("a@example.com"))).isInstanceOf(IllegalStateException.class);
    }
}

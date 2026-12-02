package com.grioteproject.platform.depot.application;

import com.grioteproject.platform.mail.domain.ReviewDecisionEmail;
import com.grioteproject.platform.account.domain.model.Role;
import com.grioteproject.platform.depot.domain.model.ProofKind;
import com.grioteproject.platform.shared.exception.BadRequestException;
import com.grioteproject.platform.shared.exception.ForbiddenException;
import com.grioteproject.platform.shared.exception.NotFoundException;
import com.grioteproject.platform.shared.publication.ReviewStatus;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;

class DepotReviewServiceTest {

    private final DepotFixture f = new DepotFixture();

    @Test
    @DisplayName("only the author sends a draft to review")
    void submit() {
        Long id = f.ready(f.owner, "T").depot().getId();

        assertThatThrownBy(() -> f.review.submit(f.other.getId(), id)).isInstanceOf(ForbiddenException.class);
        assertThat(f.review.submit(f.owner.getId(), id).depot().getReview().status()).isEqualTo(ReviewStatus.PENDING);
        assertThat(f.depots.stored(id).getReview().status()).isEqualTo(ReviewStatus.PENDING);
        assertThatThrownBy(() -> f.review.submit(f.owner.getId(), id)).isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("a draft missing details, summary or the PDF cannot be sent to review, and the message lists what is missing")
    void submitNeedsACompleteThesis() {
        Long id = f.draft(f.owner, "T").depot().getId();
        f.depots.save(f.depots.stored(id).toBuilder().description(null).build());

        assertThatThrownBy(() -> f.review.submit(f.owner.getId(), id)).isInstanceOf(BadRequestException.class)
                .hasMessageContaining("le niveau").hasMessageContaining("l'année de soutenance")
                .hasMessageContaining("le résumé").hasMessageContaining("le mémoire au format PDF");
        assertThat(f.depots.stored(id).getReview().status()).isEqualTo(ReviewStatus.DRAFT);
    }

    @Test
    @DisplayName("a member nobody has vouched for must also give identity, enrolment and work proofs, and is told which")
    void aNewMemberNeedsAllTheProofs() {
        Long id = f.draft(f.owner, "T").depot().getId();
        f.service.update(f.viewer(f.owner), id, new DepotChanges(null, "desc", null, null, DepotFixture.details()), null,
                java.util.List.of(DepotFixture.pdf("t.pdf")));
        f.proof(id, ProofKind.WORK);

        assertThatThrownBy(() -> f.review.submit(f.owner.getId(), id)).isInstanceOf(BadRequestException.class)
                .hasMessageContaining("une pièce d'identité").hasMessageContaining("un justificatif de scolarité")
                .hasMessageNotContaining("une preuve de la soutenance");
        assertThat(f.review.listMissingForReview(f.viewer(f.owner), id))
                .containsExactly("une pièce d'identité", "un justificatif de scolarité");

        f.proof(id, ProofKind.IDENTITY);
        f.proof(id, ProofKind.ENROLMENT);

        assertThat(f.review.listMissingForReview(f.viewer(f.owner), id)).isEmpty();
        assertThat(f.review.submit(f.owner.getId(), id).depot().getReview().status()).isEqualTo(ReviewStatus.PENDING);
    }

    @Test
    @DisplayName("a verified author only gives the proof of the soutenance, an admin does too")
    void aVerifiedAuthorGivesTheWorkProofOnly() {
        f.accounts.save(f.accounts.findById(f.owner.getId()).orElseThrow().toBuilder().role(Role.AUTHOR).build());
        Long id = f.draft(f.owner, "T").depot().getId();
        f.service.update(f.viewer(f.owner), id, new DepotChanges(null, "desc", null, null, DepotFixture.details()), null,
                java.util.List.of(DepotFixture.pdf("t.pdf")));

        assertThat(f.review.listMissingForReview(f.viewer(f.owner), id)).containsExactly("une preuve de la soutenance");
        f.proof(id, ProofKind.WORK);
        assertThat(f.review.listMissingForReview(f.viewer(f.owner), id)).isEmpty();
    }

    @Test
    @DisplayName("only the owner or an admin can ask what a depot is missing: for anyone else it does not exist")
    void readinessIsPrivate() {
        Long id = f.draft(f.owner, "T").depot().getId();

        assertThat(f.review.listMissingForReview(f.viewer(f.admin), id)).isNotEmpty();
        assertThatThrownBy(() -> f.review.listMissingForReview(f.viewer(f.other), id))
                .isInstanceOf(com.grioteproject.platform.shared.exception.NotFoundException.class);
    }

    @Test
    @DisplayName("an appendix is not the thesis: without a PDF the depot is still refused")
    void anAppendixIsNotTheThesis() {
        DepotView created = f.service.create(f.owner.getId(), new DepotDraft("T", "desc", null, null, DepotFixture.details(), null), null,
                java.util.List.of(new com.grioteproject.platform.storage.domain.Upload("annexe.png", "image/png", new byte[]{1})));

        assertThatThrownBy(() -> f.review.submit(f.owner.getId(), created.depot().getId()))
                .isInstanceOf(BadRequestException.class).hasMessageContaining("le mémoire au format PDF");
    }

    @Test
    @DisplayName("approving publishes the depot, stamps the date and tells its author")
    void approve() {
        Long id = f.ready(f.owner, "Mon dépôt").depot().getId();
        f.review.submit(f.owner.getId(), id);

        DepotView approved = f.review.approve(id);

        assertThat(approved.depot().getReview().status()).isEqualTo(ReviewStatus.PUBLISHED);
        assertThat(approved.depot().getReview().publishedAt()).isEqualTo(f.clock.instant());
        ArgumentCaptor<ReviewDecisionEmail> sent = ArgumentCaptor.forClass(ReviewDecisionEmail.class);
        verify(f.mail).send(sent.capture());
        assertThat(sent.getValue().to()).isEqualTo("owner@example.com");
        assertThat(sent.getValue().approved()).isTrue();
        assertThat(sent.getValue().title()).isEqualTo("Mon dépôt");
        assertThat(sent.getValue().path()).isEqualTo("/depots/" + id);
    }

    @Test
    @DisplayName("the first accepted thesis turns the member into a verified author; a rejection does not")
    void approvalMakesAnAuthor() {
        Long rejected = f.ready(f.owner, "Refusé").depot().getId();
        f.review.submit(f.owner.getId(), rejected);
        f.review.reject(rejected, "Illisible");
        assertThat(f.accounts.findById(f.owner.getId()).orElseThrow().getRole()).isEqualTo(Role.USER);

        Long id = f.ready(f.owner, "Accepté").depot().getId();
        f.review.submit(f.owner.getId(), id);
        f.review.approve(id);

        assertThat(f.accounts.findById(f.owner.getId()).orElseThrow().getRole()).isEqualTo(Role.AUTHOR);
        assertThat(f.accounts.findById(f.other.getId()).orElseThrow().getRole()).isEqualTo(Role.USER);
    }

    @Test
    @DisplayName("an admin who deposits a thesis stays an admin when it is accepted")
    void anAdminStaysAnAdmin() {
        Long id = f.ready(f.admin, "Thèse de l'équipe").depot().getId();
        f.review.submit(f.admin.getId(), id);
        f.review.approve(id);

        assertThat(f.accounts.findById(f.admin.getId()).orElseThrow().getRole()).isEqualTo(Role.ADMIN);
    }

    @Test
    @DisplayName("rejecting keeps the reason, tells the author, and lets them submit again")
    void reject() {
        Long id = f.ready(f.owner, "T").depot().getId();
        f.review.submit(f.owner.getId(), id);

        DepotView rejected = f.review.reject(id, "  Document illisible ");

        assertThat(rejected.depot().getReview().status()).isEqualTo(ReviewStatus.REJECTED);
        assertThat(f.depots.stored(id).getReview().rejectionReason()).isEqualTo("Document illisible");
        ArgumentCaptor<ReviewDecisionEmail> sent = ArgumentCaptor.forClass(ReviewDecisionEmail.class);
        verify(f.mail).send(sent.capture());
        assertThat(sent.getValue().approved()).isFalse();
        assertThat(sent.getValue().reason()).isEqualTo("Document illisible");
        assertThat(f.review.submit(f.owner.getId(), id).depot().getReview().status()).isEqualTo(ReviewStatus.PENDING);
    }

    @Test
    @DisplayName("archiving and unarchiving move a depot out of and back into publication, keeping its date")
    void archive() {
        DepotView published = f.published(f.owner, "T");
        Long id = published.depot().getId();

        assertThat(f.review.archive(id).depot().getReview().status()).isEqualTo(ReviewStatus.ARCHIVED);
        DepotView back = f.review.unarchive(id);

        assertThat(back.depot().getReview().status()).isEqualTo(ReviewStatus.PUBLISHED);
        assertThat(back.depot().getReview().publishedAt()).isEqualTo(published.depot().getReview().publishedAt());
        assertThatThrownBy(() -> f.review.unarchive(id)).isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("an unknown depot is not found")
    void unknown() {
        assertThatThrownBy(() -> f.review.approve(99L)).isInstanceOf(NotFoundException.class);
    }
}

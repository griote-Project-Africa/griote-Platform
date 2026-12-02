package com.grioteproject.platform.depot.application;

import com.grioteproject.platform.mail.domain.ReviewDecisionEmail;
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
        Long id = f.draft(f.owner, "T").depot().getId();

        assertThatThrownBy(() -> f.review.submit(f.other.getId(), id)).isInstanceOf(ForbiddenException.class);
        assertThat(f.review.submit(f.owner.getId(), id).depot().getReview().status()).isEqualTo(ReviewStatus.PENDING);
        assertThat(f.depots.stored(id).getReview().status()).isEqualTo(ReviewStatus.PENDING);
        assertThatThrownBy(() -> f.review.submit(f.owner.getId(), id)).isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("approving publishes the depot, stamps the date and tells its author")
    void approve() {
        Long id = f.draft(f.owner, "Mon dépôt").depot().getId();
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
    @DisplayName("rejecting keeps the reason, tells the author, and lets them submit again")
    void reject() {
        Long id = f.draft(f.owner, "T").depot().getId();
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

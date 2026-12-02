package com.grioteproject.platform.shared.publication;

import com.grioteproject.platform.shared.exception.BadRequestException;
import com.grioteproject.platform.shared.exception.ForbiddenException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReviewedTest {

    @Test
    @DisplayName("the author sends a draft to review")
    void submitsADraft() {
        assertThat(Reviewed.draft().submit(1L, 1L).status()).isEqualTo(ReviewStatus.PENDING);
    }

    @Test
    @DisplayName("someone else cannot submit it")
    void strangerCannotSubmit() {
        assertThatThrownBy(() -> Reviewed.draft().submit(1L, 2L)).isInstanceOf(ForbiddenException.class);
    }

    @Test
    @DisplayName("a published piece cannot be submitted again")
    void publishedCannotBeSubmitted() {
        Reviewed published = Reviewed.draft().approve(Instant.now());

        assertThatThrownBy(() -> published.submit(1L, 1L)).isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("a rejected piece comes back to review once corrected")
    void rejectedCanBeResubmitted() {
        Reviewed rejected = Reviewed.draft().submit(1L, 1L).reject("  Trop court  ");

        assertThat(rejected.rejectionReason()).isEqualTo("Trop court");
        assertThat(rejected.submit(1L, 1L).status()).isEqualTo(ReviewStatus.PENDING);
    }

    @Test
    @DisplayName("approving publishes it, stamps the date and forgets the rejection reason")
    void approveClearsTheReason() {
        Instant now = Instant.parse("2026-01-01T10:00:00Z");

        Reviewed approved = Reviewed.draft().reject("Non").approve(now);

        assertThat(approved.status()).isEqualTo(ReviewStatus.PUBLISHED);
        assertThat(approved.publishedAt()).isEqualTo(now);
        assertThat(approved.rejectionReason()).isNull();
    }

    @Test
    @DisplayName("an archived piece goes back online with its first publication date")
    void unarchiveKeepsTheDate() {
        Instant first = Instant.parse("2026-01-01T10:00:00Z");

        Reviewed back = Reviewed.draft().approve(first).archive().unarchive();

        assertThat(back.status()).isEqualTo(ReviewStatus.PUBLISHED);
        assertThat(back.publishedAt()).isEqualTo(first);
        assertThatThrownBy(() -> back.unarchive()).isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("a blank rejection reason is stored as no reason")
    void blankReason() {
        assertThat(Reviewed.draft().reject("   ").rejectionReason()).isNull();
    }

    @Test
    @DisplayName("a reviewer sends a pending piece back with a note, and the author gets the move again")
    void changesCanBeRequested() {
        Reviewed pending = Reviewed.draft().submit(1L, 1L);

        Reviewed asked = pending.requestChanges("  Joignez la page de garde signée ");

        assertThat(asked.status()).isEqualTo(ReviewStatus.CHANGES_REQUESTED);
        assertThat(asked.rejectionReason()).isEqualTo("Joignez la page de garde signée");
        assertThat(asked.awaitsAuthor()).isTrue();
        assertThat(asked.submit(1L, 1L).status()).isEqualTo(ReviewStatus.PENDING);
    }

    @Test
    @DisplayName("changes are requested only of a pending piece, and always with a note")
    void changesNeedAPendingPieceAndANote() {
        assertThatThrownBy(() -> Reviewed.draft().requestChanges("Complétez")).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> Reviewed.draft().approve(Instant.now()).requestChanges("Complétez"))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> Reviewed.draft().submit(1L, 1L).requestChanges("  ")).isInstanceOf(BadRequestException.class)
                .hasMessageContaining("compléter");
    }

    @Test
    @DisplayName("the author has the move on a draft, a rejection and a request for changes, and on nothing else")
    void whoHasTheMove() {
        Reviewed pending = Reviewed.draft().submit(1L, 1L);

        assertThat(Reviewed.draft().awaitsAuthor()).isTrue();
        assertThat(pending.reject("Non").awaitsAuthor()).isTrue();
        assertThat(pending.awaitsAuthor()).isFalse();
        assertThat(pending.approve(Instant.now()).awaitsAuthor()).isFalse();
        assertThat(pending.approve(Instant.now()).archive().awaitsAuthor()).isFalse();
    }
}

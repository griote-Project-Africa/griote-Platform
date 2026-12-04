package com.grioteproject.platform.content.application;

import com.grioteproject.platform.mail.domain.ReviewDecisionEmail;
import com.grioteproject.platform.shared.exception.BadRequestException;
import com.grioteproject.platform.shared.exception.ForbiddenException;
import com.grioteproject.platform.shared.exception.NotFoundException;
import com.grioteproject.platform.shared.publication.ReviewStatus;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class ArticleReviewServiceTest {

    private final ContentFixture f = new ContentFixture();

    @Test
    @DisplayName("the author submits a draft; nobody else does")
    void submit() {
        Long id = f.draft(f.author, "Titre").article().getId();

        assertThatThrownBy(() -> f.review.submit(f.other.getId(), id)).isInstanceOf(ForbiddenException.class);
        ArticleView pending = f.review.submit(f.author.getId(), id);

        assertThat(pending.article().getReview().status()).isEqualTo(ReviewStatus.PENDING);
        assertThat(f.articles.stored(id).getReview().status()).isEqualTo(ReviewStatus.PENDING);
        assertThatThrownBy(() -> f.review.submit(f.author.getId(), id)).isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("approving publishes the article with the date and tells its author")
    void approve() {
        Long id = f.draft(f.author, "Titre").article().getId();
        f.review.submit(f.author.getId(), id);

        ArticleView published = f.review.approve(id);

        assertThat(published.article().getReview().status()).isEqualTo(ReviewStatus.PUBLISHED);
        assertThat(published.article().getReview().publishedAt()).isEqualTo(f.clock.instant());
        ArgumentCaptor<ReviewDecisionEmail> sent = ArgumentCaptor.forClass(ReviewDecisionEmail.class);
        verify(f.mail).send(sent.capture());
        assertThat(sent.getValue().to()).isEqualTo("author@example.com");
        assertThat(sent.getValue().kind()).isEqualTo("article");
        assertThat(sent.getValue().approved()).isTrue();
    }

    @Test
    @DisplayName("rejecting keeps the reason, tells the author, and lets them submit again")
    void reject() {
        Long id = f.draft(f.author, "Titre").article().getId();
        f.review.submit(f.author.getId(), id);

        ArticleView rejected = f.review.reject(id, "  Trop court ");

        assertThat(rejected.article().getReview().status()).isEqualTo(ReviewStatus.REJECTED);
        assertThat(rejected.article().getReview().rejectionReason()).isEqualTo("Trop court");
        ArgumentCaptor<ReviewDecisionEmail> sent = ArgumentCaptor.forClass(ReviewDecisionEmail.class);
        verify(f.mail).send(sent.capture());
        assertThat(sent.getValue().approved()).isFalse();
        assertThat(sent.getValue().reason()).isEqualTo("Trop court");
        assertThat(f.review.submit(f.author.getId(), id).article().getReview().status()).isEqualTo(ReviewStatus.PENDING);
    }

    @Test
    @DisplayName("an archived article can be put back online, nothing else can")
    void archive() {
        Long id = f.published(f.author, "Titre").article().getId();

        assertThat(f.review.archive(id).article().getReview().status()).isEqualTo(ReviewStatus.ARCHIVED);
        assertThat(f.review.unarchive(id).article().getReview().status()).isEqualTo(ReviewStatus.PUBLISHED);
        assertThatThrownBy(() -> f.review.unarchive(id)).isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("archiving sends no email")
    void archiveIsSilent() {
        Long id = f.published(f.author, "Titre").article().getId();
        org.mockito.Mockito.clearInvocations(f.mail);

        f.review.archive(id);

        verify(f.mail, never()).send(org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("scheduling stores the date without publishing; unscheduling removes it")
    void schedule() {
        Long id = f.draft(f.author, "Titre").article().getId();
        Instant later = f.clock.instant().plusSeconds(3600);

        f.review.schedule(id, later);

        assertThat(f.articles.stored(id).getScheduledAt()).isEqualTo(later);
        assertThat(f.articles.stored(id).getReview().status()).isEqualTo(ReviewStatus.DRAFT);
        assertThatThrownBy(() -> f.review.schedule(id, f.clock.instant())).isInstanceOf(BadRequestException.class);
        f.review.unschedule(id);
        assertThat(f.articles.stored(id).getScheduledAt()).isNull();
        assertThatThrownBy(() -> f.review.schedule(99L, later)).isInstanceOf(NotFoundException.class);
        verify(f.mail, never()).send(any());
    }

    @Test
    @DisplayName("publishing a scheduled article by hand drops its schedule")
    void approveDropsTheSchedule() {
        Long id = f.draft(f.author, "Titre").article().getId();
        f.review.schedule(id, f.clock.instant().plusSeconds(3600));

        f.review.approve(id);

        assertThat(f.articles.stored(id).getScheduledAt()).isNull();
    }
}

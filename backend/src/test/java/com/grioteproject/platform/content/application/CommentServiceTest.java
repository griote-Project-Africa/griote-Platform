package com.grioteproject.platform.content.application;

import com.grioteproject.platform.shared.exception.BadRequestException;
import com.grioteproject.platform.shared.exception.ForbiddenException;
import com.grioteproject.platform.shared.exception.NotFoundException;
import com.grioteproject.platform.shared.exception.TooManyRequestsException;
import com.grioteproject.platform.shared.paging.PageQuery;
import com.grioteproject.platform.shared.paging.Paged;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommentServiceTest {

    private final ContentFixture f = new ContentFixture();

    @Test
    @DisplayName("a member comments a published article: the text is trimmed and the author shown, without their email")
    void adds() {
        Long article = f.published(f.author, "Un article").article().getId();

        CommentView added = f.comments.add(f.other.getId(), article, "  Merci pour cet article  ");

        assertThat(added.comment().id()).isNotNull();
        assertThat(added.comment().body()).isEqualTo("Merci pour cet article");
        assertThat(added.comment().createdAt()).isEqualTo(f.time.instant());
        assertThat(added.author().id()).isEqualTo(f.other.getId());
        assertThat(f.commentStore.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("only a published article takes comments; an empty or huge one is refused")
    void guards() {
        Long draft = f.draft(f.author, "Brouillon").article().getId();
        Long article = f.published(f.author, "Publié").article().getId();

        assertThatThrownBy(() -> f.comments.add(f.other.getId(), draft, "Salut")).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> f.comments.add(f.other.getId(), 99L, "Salut")).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> f.comments.add(f.other.getId(), article, "   ")).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> f.comments.add(f.other.getId(), article, "x".repeat(2001))).isInstanceOf(BadRequestException.class);
        assertThat(f.commentStore.count()).isZero();
    }

    @Test
    @DisplayName("five comments in ten minutes, then a wait: the sixth is refused until the window has passed")
    void rateLimit() {
        Long article = f.published(f.author, "Un article").article().getId();
        for (int i = 0; i < CommentServiceImpl.MAX_PER_WINDOW; i++) f.comments.add(f.other.getId(), article, "Commentaire " + i);

        assertThatThrownBy(() -> f.comments.add(f.other.getId(), article, "Un de trop")).isInstanceOf(TooManyRequestsException.class);
        f.comments.add(f.admin.getId(), article, "Un autre membre n'est pas gêné");

        f.time.advance(CommentServiceImpl.WINDOW.plus(Duration.ofSeconds(1)));
        f.comments.add(f.other.getId(), article, "Après l'attente");
        assertThat(f.commentStore.count()).isEqualTo(7);
    }

    @Test
    @DisplayName("the list is paged, oldest first, hidden for an unpublished article")
    void lists() {
        Long article = f.published(f.author, "Un article").article().getId();
        Long draft = f.draft(f.author, "Brouillon").article().getId();
        f.comments.add(f.other.getId(), article, "Premier");
        f.time.advance(Duration.ofMinutes(1));
        f.comments.add(f.admin.getId(), article, "Deuxième");

        Paged<CommentView> page = f.comments.list(article, new PageQuery(0, 1));

        assertThat(page.total()).isEqualTo(2);
        assertThat(page.items()).extracting(view -> view.comment().body()).containsExactly("Premier");
        assertThat(page.items().get(0).author().firstName()).isEqualTo("Awa");
        assertThatThrownBy(() -> f.comments.list(draft, new PageQuery(0, 10))).isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("the author or an admin deletes a comment, nobody else")
    void deletes() {
        Long article = f.published(f.author, "Un article").article().getId();
        Long first = f.comments.add(f.other.getId(), article, "Un").comment().id();
        Long second = f.comments.add(f.other.getId(), article, "Deux").comment().id();

        assertThatThrownBy(() -> f.comments.delete(f.viewer(f.account("autre@example.com", com.grioteproject.platform.account.domain.model.Role.USER)), first))
                .isInstanceOf(ForbiddenException.class);
        f.comments.delete(f.viewer(f.other), first);
        f.comments.delete(f.viewer(f.admin), second);

        assertThat(f.commentStore.count()).isZero();
        assertThatThrownBy(() -> f.comments.delete(f.viewer(f.admin), second)).isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("a reader reports the comment of someone else once; one's own comment cannot be reported")
    void reports() {
        Long article = f.published(f.author, "Un article").article().getId();
        Long comment = f.comments.add(f.other.getId(), article, "Un propos").comment().id();

        f.comments.report(f.admin.getId(), comment, "  Hors sujet ");
        f.comments.report(f.admin.getId(), comment, "Hors sujet");

        assertThat(f.commentStore.reportsOn(comment)).isEqualTo(1);
        assertThatThrownBy(() -> f.comments.report(f.other.getId(), comment, null)).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> f.comments.report(f.admin.getId(), comment, "x".repeat(501))).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> f.comments.report(f.admin.getId(), 99L, null)).isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("the moderation queue shows the reported comments with their author, and dismissing empties it without deleting")
    void moderation() {
        Long article = f.published(f.author, "Un article").article().getId();
        Long comment = f.comments.add(f.other.getId(), article, "Un propos").comment().id();
        f.comments.add(f.other.getId(), article, "Un autre");
        f.comments.report(f.admin.getId(), comment, "Insulte");

        Paged<ReportedCommentView> queue = f.comments.listReported(new PageQuery(0, 10));

        assertThat(queue.total()).isEqualTo(1);
        assertThat(queue.items().get(0).comment().comment().body()).isEqualTo("Un propos");
        assertThat(queue.items().get(0).comment().author().id()).isEqualTo(f.other.getId());
        assertThat(queue.items().get(0).reports()).isEqualTo(1);
        assertThat(queue.items().get(0).lastReason()).isEqualTo("Insulte");

        f.comments.dismissReports(comment);

        assertThat(f.comments.listReported(new PageQuery(0, 10)).items()).isEmpty();
        assertThat(f.commentStore.count()).isEqualTo(2);
        assertThatThrownBy(() -> f.comments.dismissReports(99L)).isInstanceOf(NotFoundException.class);
    }
}

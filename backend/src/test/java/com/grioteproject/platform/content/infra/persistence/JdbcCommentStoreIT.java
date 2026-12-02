package com.grioteproject.platform.content.infra.persistence;

import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.port.AccountStore;
import com.grioteproject.platform.content.domain.model.Article;
import com.grioteproject.platform.content.domain.model.Comment;
import com.grioteproject.platform.content.domain.model.ReportedComment;
import com.grioteproject.platform.content.domain.port.ArticleStore;
import com.grioteproject.platform.content.domain.port.CommentStore;
import com.grioteproject.platform.shared.paging.PageQuery;
import com.grioteproject.platform.shared.paging.Paged;
import com.grioteproject.platform.shared.publication.ReviewStatus;
import com.grioteproject.platform.shared.publication.Reviewed;
import com.grioteproject.platform.support.PostgresIT;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class JdbcCommentStoreIT extends PostgresIT {

    private static final Instant NOW = Instant.parse("2026-06-01T10:00:00Z");

    @Autowired
    private CommentStore comments;
    @Autowired
    private ArticleStore articles;
    @Autowired
    private AccountStore accounts;
    @Autowired
    private JdbcClient jdbc;

    private Long account(String email) {
        return accounts.save(Account.builder().email(email).passwordHash("x").firstName("A").lastName("B").build()).getId();
    }

    private Long article(Long author, String title) {
        return articles.save(Article.builder().authorId(author).title(title).slug(title.toLowerCase().replace(' ', '-'))
                .content("<p>texte</p>").review(new Reviewed(ReviewStatus.PUBLISHED, null, NOW)).tagIds(new ArrayList<>()).build()).getId();
    }

    private Comment comment(Long article, Long author, String body, Instant at) {
        return comments.save(Comment.write(article, author, body, at));
    }

    @Test
    @DisplayName("a comment round-trips and the list of an article is paged oldest first, with the total")
    void roundTripAndPaging() {
        Long writer = account("team@example.com");
        Long reader = account("reader@example.com");
        Long article = article(writer, "Un article");
        Long other = article(writer, "Un autre");
        Comment first = comment(article, reader, "Premier", NOW);
        comment(article, writer, "Deuxième", NOW.plusSeconds(60));
        comment(article, reader, "Troisième", NOW.plusSeconds(120));
        comment(other, reader, "Ailleurs", NOW);

        assertThat(comments.findById(first.id())).contains(first);
        Paged<Comment> page = comments.findByArticle(article, new PageQuery(0, 2));
        assertThat(page.items()).extracting(Comment::body).containsExactly("Premier", "Deuxième");
        assertThat(page.total()).isEqualTo(3);
        assertThat(comments.findByArticle(article, new PageQuery(1, 2)).items()).extracting(Comment::body).containsExactly("Troisième");
        assertThat(comments.findByArticle(article, new PageQuery(5, 2)).items()).isEmpty();
    }

    @Test
    @DisplayName("deleting a comment, or its article, removes it")
    void deletes() {
        Long writer = account("team@example.com");
        Long article = article(writer, "Un article");
        Comment one = comment(article, writer, "Un", NOW);
        Comment two = comment(article, writer, "Deux", NOW);

        comments.delete(one.id());
        assertThat(comments.findById(one.id())).isEmpty();

        articles.delete(article);
        assertThat(comments.findById(two.id())).isEmpty();
    }

    @Test
    @DisplayName("what an account wrote since an instant is counted, for the rate limit")
    void countsRecentComments() {
        Long writer = account("team@example.com");
        Long reader = account("reader@example.com");
        Long article = article(writer, "Un article");
        comment(article, reader, "Ancien", NOW.minusSeconds(3600));
        comment(article, reader, "Récent", NOW);
        comment(article, writer, "Autre", NOW);

        assertThat(comments.countByAuthorSince(reader, NOW.minusSeconds(600))).isEqualTo(1);
        assertThat(comments.countByAuthorSince(reader, NOW.minusSeconds(7200))).isEqualTo(2);
    }

    @Test
    @DisplayName("a reader reports a comment once, the reported list is the most reported first, and clearing empties it")
    void reports() {
        Long writer = account("team@example.com");
        Long one = account("one@example.com");
        Long two = account("two@example.com");
        Long article = article(writer, "Un article");
        Comment calm = comment(article, writer, "Calme", NOW);
        Comment rude = comment(article, writer, "Insultant", NOW);
        comment(article, writer, "Jamais signalé", NOW);

        comments.report(calm.id(), one, "Pas d'accord");
        comments.report(rude.id(), one, "Insulte");
        comments.report(rude.id(), one, "Insulte encore");
        comments.report(rude.id(), two, "Insulte");

        Paged<ReportedComment> reported = comments.findReported(new PageQuery(0, 10));
        assertThat(reported.total()).isEqualTo(2);
        assertThat(reported.items()).extracting(r -> r.comment().body()).containsExactly("Insultant", "Calme");
        assertThat(reported.items()).extracting(ReportedComment::reports).containsExactly(2L, 1L);
        assertThat(reported.items().get(0).lastReason()).isEqualTo("Insulte");

        comments.clearReports(rude.id());
        assertThat(comments.findReported(new PageQuery(0, 10)).items()).extracting(r -> r.comment().body()).containsExactly("Calme");
        assertThat(comments.findReported(new PageQuery(3, 10)).total()).isEqualTo(1);
    }
}

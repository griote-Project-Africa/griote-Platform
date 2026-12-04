package com.grioteproject.platform.content.infra.persistence;

import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.port.AccountStore;
import com.grioteproject.platform.content.domain.model.Article;
import com.grioteproject.platform.content.domain.model.ArticleKind;
import com.grioteproject.platform.content.domain.model.ArticleSearch;
import com.grioteproject.platform.content.domain.port.ArticleStore;
import com.grioteproject.platform.shared.publication.ReviewStatus;
import com.grioteproject.platform.shared.publication.Reviewed;
import com.grioteproject.platform.support.PostgresIT;
import com.grioteproject.platform.taxonomy.domain.model.Category;
import com.grioteproject.platform.taxonomy.domain.model.Tag;
import com.grioteproject.platform.taxonomy.domain.port.CategoryStore;
import com.grioteproject.platform.taxonomy.domain.port.TagStore;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Transactional
class JdbcArticleStoreIT extends PostgresIT {

    @Autowired
    private ArticleStore articles;
    @Autowired
    private AccountStore accounts;
    @Autowired
    private CategoryStore categories;
    @Autowired
    private TagStore tags;
    @Autowired
    private JdbcClient jdbc;

    private Long account(String email) {
        return accounts.save(Account.builder().email(email).passwordHash("x").firstName("A").lastName("B").build()).getId();
    }

    private Long tag(String name) {
        return tags.save(Tag.builder().name(name).slug(name.toLowerCase()).build()).getId();
    }

    private Article article(Long author, String title, ReviewStatus status) {
        return articles.save(Article.builder().authorId(author).title(title).slug(title.toLowerCase().replace(' ', '-'))
                .content("<p>texte</p>").review(new Reviewed(status, null, null)).tagIds(new ArrayList<>()).build());
    }

    @Test
    @DisplayName("an article round-trips through every column, with its tags")
    void roundTrip() {
        Long author = account("awa@example.com");
        Category category = categories.save(Category.builder().name("Histoire").slug("histoire").build());
        Long afrique = tag("Afrique");
        Long culture = tag("Culture");
        Instant published = Instant.parse("2026-03-04T05:06:07Z");
        Article saved = articles.save(Article.builder().authorId(author).categoryId(category.getId()).kind(ArticleKind.TRAINING).title("Titre")
                .slug("titre").subtitle("Sous-titre").content("<p>Corps</p>").coverImage("/api/files/cover.png")
                .readTimeMinutes(4).review(new Reviewed(ReviewStatus.REJECTED, "Trop court", published))
                .tagIds(new ArrayList<>(List.of(culture, afrique))).build());

        Article read = articles.findById(saved.getId()).orElseThrow();

        assertThat(read.getAuthorId()).isEqualTo(author);
        assertThat(read.getCategoryId()).isEqualTo(category.getId());
        assertThat(read.getKind()).isEqualTo(ArticleKind.TRAINING);
        assertThat(read.getTitle()).isEqualTo("Titre");
        assertThat(read.getSlug()).isEqualTo("titre");
        assertThat(read.getSubtitle()).isEqualTo("Sous-titre");
        assertThat(read.getContent()).isEqualTo("<p>Corps</p>");
        assertThat(read.getCoverImage()).isEqualTo("/api/files/cover.png");
        assertThat(read.getReadTimeMinutes()).isEqualTo(4);
        assertThat(read.getReview()).isEqualTo(new Reviewed(ReviewStatus.REJECTED, "Trop court", published));
        assertThat(read.getTagIds()).containsExactly(afrique, culture);
        assertThat(read.getViewCount()).isZero();
    }

    @Test
    @DisplayName("an update changes the row and replaces the tags, keeps the slug and leaves the view count alone")
    void update() {
        Long author = account("awa@example.com");
        Long a = tag("A");
        Long b = tag("B");
        Long c = tag("C");
        Article saved = articles.save(Article.builder().authorId(author).title("Titre").slug("titre").content("x")
                .tagIds(new ArrayList<>(List.of(a, b))).build());
        articles.incrementViews(saved.getId());

        Article stale = articles.findById(saved.getId()).orElseThrow();
        stale.setTitle("Nouveau");
        stale.setSlug("changed-slug");
        stale.setViewCount(0);
        stale.setTagIds(new ArrayList<>(List.of(b, c)));
        stale.setReview(Reviewed.draft().approve(Instant.parse("2026-01-01T00:00:00Z")));
        articles.save(stale);

        Article read = articles.findById(saved.getId()).orElseThrow();
        assertThat(read.getTitle()).isEqualTo("Nouveau");
        assertThat(read.getSlug()).isEqualTo("titre");
        assertThat(read.getViewCount()).isEqualTo(1);
        assertThat(read.getTagIds()).containsExactly(b, c);
        assertThat(read.getReview().status()).isEqualTo(ReviewStatus.PUBLISHED);

        read.setTagIds(new ArrayList<>());
        articles.save(read);
        assertThat(articles.findById(saved.getId()).orElseThrow().getTagIds()).isEmpty();
    }

    @Test
    @DisplayName("a slug can be asked about and cannot be used twice")
    void slugs() {
        Long author = account("awa@example.com");
        article(author, "Titre", ReviewStatus.DRAFT);

        assertThat(articles.slugTaken("titre")).isTrue();
        assertThat(articles.slugTaken("autre")).isFalse();
        assertThatThrownBy(() -> article(author, "Titre", ReviewStatus.DRAFT)).isInstanceOf(DuplicateKeyException.class);
    }

    @Test
    @DisplayName("the search and the count apply visibility and filters, newest first")
    void searchAndCount() {
        Long awa = account("awa@example.com");
        Long kofi = account("kofi@example.com");
        Category category = categories.save(Category.builder().name("Histoire").slug("histoire").build());
        Article awaDraft = article(awa, "Brouillon awa", ReviewStatus.DRAFT);
        Article kofiDraft = article(kofi, "Brouillon kofi", ReviewStatus.DRAFT);
        Article kofiPublished = article(kofi, "Publie kofi", ReviewStatus.PUBLISHED);
        kofiPublished.setCategoryId(category.getId());
        articles.save(kofiPublished);

        ArticleSearch visitors = new ArticleSearch(null, null, null, false, null, null);
        ArticleSearch asAwa = new ArticleSearch(null, null, null, false, awa, null);
        ArticleSearch admin = new ArticleSearch(null, null, null, true, awa, null);
        ArticleSearch kofis = new ArticleSearch(kofi, null, null, true, awa, null);
        ArticleSearch categorised = new ArticleSearch(null, category.getId(), null, true, awa, null);
        ArticleSearch drafts = new ArticleSearch(null, null, ReviewStatus.DRAFT, true, awa, null);

        assertThat(ids(articles.search(visitors))).containsExactly(kofiPublished.getId());
        assertThat(ids(articles.search(asAwa))).containsExactly(kofiPublished.getId(), awaDraft.getId());
        assertThat(ids(articles.search(admin))).containsExactly(kofiPublished.getId(), kofiDraft.getId(), awaDraft.getId());
        assertThat(ids(articles.search(kofis))).containsExactly(kofiPublished.getId(), kofiDraft.getId());
        assertThat(ids(articles.search(categorised))).containsExactly(kofiPublished.getId());
        assertThat(ids(articles.search(drafts))).containsExactly(kofiDraft.getId(), awaDraft.getId());
        for (ArticleSearch search : List.of(visitors, asAwa, admin, kofis, categorised, drafts)) {
            assertThat(articles.count(search)).isEqualTo(articles.search(search).size());
        }
    }

    @Test
    @DisplayName("the tags of a whole list come back with it, whatever its size")
    void searchLoadsTags() {
        Long author = account("awa@example.com");
        Long tag = tag("Afrique");
        for (int i = 0; i < 5; i++) {
            articles.save(Article.builder().authorId(author).title("A" + i).slug("a" + i).content("x")
                    .review(new Reviewed(ReviewStatus.PUBLISHED, null, null)).tagIds(new ArrayList<>(List.of(tag))).build());
        }

        List<Article> found = articles.search(new ArticleSearch(null, null, null, true, author, null));

        assertThat(found).hasSize(5);
        assertThat(found).allSatisfy(article -> assertThat(article.getTagIds()).containsExactly(tag));
    }

    @Test
    @DisplayName("views are incremented in SQL")
    void views() {
        Long author = account("awa@example.com");
        Article article = article(author, "Titre", ReviewStatus.PUBLISHED);

        articles.incrementViews(article.getId());
        articles.incrementViews(article.getId());
        articles.incrementViews(0L);

        assertThat(articles.findById(article.getId()).orElseThrow().getViewCount()).isEqualTo(2);
    }

    @Test
    @DisplayName("deleting an article removes its tag links; deleting an account removes its articles")
    void cascades() {
        Long author = account("awa@example.com");
        Long tag = tag("Afrique");
        Article article = articles.save(Article.builder().authorId(author).title("T").slug("t").content("x")
                .tagIds(new ArrayList<>(List.of(tag))).build());
        Article second = article(author, "Deux", ReviewStatus.DRAFT);

        articles.delete(article.getId());
        assertThat(count("article_tags")).isZero();

        accounts.delete(author);
        assertThat(articles.findById(second.getId())).isEmpty();
    }

    @Test
    @DisplayName("deleting a category leaves its articles without one, deleting a tag unlinks it")
    void classificationRemoval() {
        Long author = account("awa@example.com");
        Category category = categories.save(Category.builder().name("Histoire").slug("histoire").build());
        Long tag = tag("Afrique");
        Article article = articles.save(Article.builder().authorId(author).categoryId(category.getId()).title("T").slug("t")
                .content("x").tagIds(new ArrayList<>(List.of(tag))).build());

        categories.delete(category.getId());
        tags.delete(tag);

        Article read = articles.findById(article.getId()).orElseThrow();
        assertThat(read.getCategoryId()).isNull();
        assertThat(read.getTagIds()).isEmpty();
    }

    private long count(String table) {
        return jdbc.sql("SELECT count(*) FROM " + table).query(Long.class).single();
    }

    private static List<Long> ids(List<Article> found) {
        return found.stream().map(Article::getId).toList();
    }

    @Test
    @DisplayName("the list and the count narrow to one kind, and an update can change it")
    void kinds() {
        Long author = account("awa@example.com");
        Article training = articles.save(Article.builder().authorId(author).kind(ArticleKind.TRAINING).title("Formation").slug("formation")
                .content("<p>x</p>").review(new Reviewed(ReviewStatus.PUBLISHED, null, Instant.now())).tagIds(new ArrayList<>()).build());
        article(author, "Autre chose", ReviewStatus.PUBLISHED);

        ArticleSearch trainings = new ArticleSearch(null, null, null, true, author, ArticleKind.TRAINING);
        assertThat(articles.search(trainings)).extracting(Article::getTitle).containsExactly("Formation");
        assertThat(articles.count(trainings)).isEqualTo(1);
        assertThat(articles.count(new ArticleSearch(null, null, null, true, author, ArticleKind.OTHER))).isEqualTo(1);

        training.setKind(ArticleKind.INFORMATION);
        articles.save(training);
        assertThat(articles.findById(training.getId()).orElseThrow().getKind()).isEqualTo(ArticleKind.INFORMATION);
    }

    @Test
    @DisplayName("the publication date round-trips, and only the drafts and pending pieces that are due go online")
    void publishDue() {
        Long author = account("awa@example.com");
        Instant now = Instant.parse("2026-06-01T10:00:00Z");
        Long due = scheduled(author, "Due", ReviewStatus.DRAFT, now);
        Long pending = scheduled(author, "Pending", ReviewStatus.PENDING, now.minusSeconds(60));
        Long later = scheduled(author, "Later", ReviewStatus.DRAFT, now.plusSeconds(60));
        Long refused = scheduled(author, "Refused", ReviewStatus.REJECTED, now.minusSeconds(60));
        Long unscheduled = article(author, "Unscheduled", ReviewStatus.DRAFT).getId();
        assertThat(articles.findById(later).orElseThrow().getScheduledAt()).isEqualTo(now.plusSeconds(60));

        assertThat(articles.publishDue(now)).isEqualTo(2);

        for (Long id : List.of(due, pending)) {
            Article published = articles.findById(id).orElseThrow();
            assertThat(published.getReview().status()).isEqualTo(ReviewStatus.PUBLISHED);
            assertThat(published.getReview().publishedAt()).isEqualTo(now);
            assertThat(published.getUpdatedAt()).isEqualTo(now);
            assertThat(published.getScheduledAt()).isNull();
        }
        assertThat(articles.findById(later).orElseThrow().getReview().status()).isEqualTo(ReviewStatus.DRAFT);
        assertThat(articles.findById(refused).orElseThrow().getReview().status()).isEqualTo(ReviewStatus.REJECTED);
        assertThat(articles.findById(unscheduled).orElseThrow().getReview().status()).isEqualTo(ReviewStatus.DRAFT);
        assertThat(articles.publishDue(now)).isZero();
    }

    private Long scheduled(Long author, String title, ReviewStatus status, Instant at) {
        Article article = article(author, title, status);
        article.setScheduledAt(at);
        return articles.save(article).getId();
    }
}

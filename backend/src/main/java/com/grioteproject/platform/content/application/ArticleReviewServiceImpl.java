package com.grioteproject.platform.content.application;

import com.grioteproject.platform.account.application.AccountDirectory;
import com.grioteproject.platform.content.domain.model.Article;
import com.grioteproject.platform.content.domain.port.ArticleStore;
import com.grioteproject.platform.mail.domain.Mailer;
import com.grioteproject.platform.mail.domain.ReviewDecisionEmail;
import com.grioteproject.platform.shared.publication.Reviewed;
import com.grioteproject.platform.taxonomy.application.TaxonomyService;

import java.time.Clock;
import java.time.Instant;
import java.util.function.UnaryOperator;

public class ArticleReviewServiceImpl implements ArticleReviewService {
    private final ArticleStore articles;
    private final AccountDirectory accounts;
    private final Mailer mail;
    private final Clock clock;
    private final ArticleLookup lookup;
    private final ArticleViews views;

    public ArticleReviewServiceImpl(ArticleStore articles, TaxonomyService taxonomy, AccountDirectory accounts,
                                    Mailer mail, Clock clock) {
        this.articles = articles;
        this.accounts = accounts;
        this.mail = mail;
        this.clock = clock;
        this.lookup = new ArticleLookup(articles);
        this.views = new ArticleViews(taxonomy, accounts);
    }

    @Override
    public ArticleView submit(Long requesterId, Long id) {
        Article article = lookup.required(id);
        return move(article, review -> review.submit(article.getAuthorId(), requesterId));
    }

    @Override
    public ArticleView approve(Long id) {
        Article article = lookup.required(id);
        ArticleView moved = move(article, review -> review.approve(clock.instant()));
        notifyAuthor(article, true, null);
        return moved;
    }

    @Override
    public ArticleView reject(Long id, String reason) {
        Article article = lookup.required(id);
        ArticleView moved = move(article, review -> review.reject(reason));
        notifyAuthor(article, false, article.getReview().rejectionReason());
        return moved;
    }

    @Override
    public ArticleView archive(Long id) {
        return move(lookup.required(id), Reviewed::archive);
    }

    @Override
    public ArticleView unarchive(Long id) {
        return move(lookup.required(id), Reviewed::unarchive);
    }

    @Override
    public ArticleView schedule(Long id, Instant at) {
        Article article = lookup.required(id);
        article.schedule(at, clock.instant());
        return saved(article);
    }

    @Override
    public ArticleView unschedule(Long id) {
        Article article = lookup.required(id);
        article.unschedule();
        return saved(article);
    }

    private ArticleView move(Article article, UnaryOperator<Reviewed> transition) {
        article.moveTo(transition.apply(article.getReview()));
        return saved(article);
    }

    private ArticleView saved(Article article) {
        article.setUpdatedAt(Instant.now());
        return views.of(articles.save(article));
    }

    private void notifyAuthor(Article article, boolean approved, String reason) {
        accounts.find(article.getAuthorId()).ifPresent(author -> mail.send(new ReviewDecisionEmail(author.email(),
                author.firstName(), "article", article.getTitle(), approved, reason, "/articles/" + article.getId())));
    }
}

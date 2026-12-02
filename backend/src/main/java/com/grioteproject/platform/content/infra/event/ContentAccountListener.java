package com.grioteproject.platform.content.infra.event;

import com.grioteproject.platform.account.domain.model.AccountDeleting;
import com.grioteproject.platform.content.application.ArticleService;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** An account going away takes its articles with it (the database cascades); the covers are ours to remove. */
@Component
class ContentAccountListener {

    private final ArticleService articles;

    ContentAccountListener(ArticleService articles) {
        this.articles = articles;
    }

    @EventListener
    void onDeleting(AccountDeleting event) {
        articles.discardWrittenBy(event.accountId());
    }
}

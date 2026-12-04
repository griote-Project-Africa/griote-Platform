package com.grioteproject.platform.content.infra.persistence;

import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.port.AccountStore;
import com.grioteproject.platform.content.application.ContentStatistics;
import com.grioteproject.platform.content.domain.model.Article;
import com.grioteproject.platform.content.domain.port.ArticleStore;
import com.grioteproject.platform.support.PostgresIT;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

@Transactional
class JdbcContentStatisticsIT extends PostgresIT {

    @Autowired
    private ContentStatistics statistics;
    @Autowired
    private ArticleStore articles;
    @Autowired
    private AccountStore accounts;

    @Test
    @DisplayName("article titles come back for the known ids only, in one query")
    void titles() {
        Long author = accounts.save(Account.builder().email("awa@example.com").passwordHash("x").firstName("A").lastName("B").build()).getId();
        Article article = articles.save(Article.builder().authorId(author).title("Un titre").slug("un-titre").content("x").build());

        assertThat(statistics.articleTitles(Set.of(article.getId(), 0L))).containsOnly(entry(article.getId(), "Un titre"));
        assertThat(statistics.articleTitles(Set.of())).isEmpty();
    }
}

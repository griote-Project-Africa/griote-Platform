package com.grioteproject.platform.content.application;

import com.grioteproject.platform.account.application.AccountSummary;
import com.grioteproject.platform.content.domain.model.Article;
import com.grioteproject.platform.taxonomy.domain.model.Category;
import com.grioteproject.platform.taxonomy.domain.model.Tag;

import java.util.List;

/** An article with its author, category and tags resolved: what the API shows. The author is null once the account is gone. */
public record ArticleView(Article article, AccountSummary author, Category category, List<Tag> tags) {
}

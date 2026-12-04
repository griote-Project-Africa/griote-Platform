package com.grioteproject.platform.content.application;

import com.grioteproject.platform.content.domain.model.ArticleKind;

import java.util.List;

/** A null field stays as it is; a given tag list replaces the current one. */
public record ArticleChanges(String title, String subtitle, String content, Long categoryId, List<Long> tagIds,
                             ArticleKind kind) {
}

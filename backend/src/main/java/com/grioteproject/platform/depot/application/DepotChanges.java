package com.grioteproject.platform.depot.application;

import java.util.List;

/** A null field stays as it is; a given tag list replaces the current one. */
public record DepotChanges(String title, String description, Long categoryId, List<Long> tagIds) {
}

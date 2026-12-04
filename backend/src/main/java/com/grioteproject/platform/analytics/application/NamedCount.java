package com.grioteproject.platform.analytics.application;

/** A category, tag, role or status with how many depots or accounts it holds; {@code id} is null when it has none. */
public record NamedCount(Long id, String name, long count) {
}

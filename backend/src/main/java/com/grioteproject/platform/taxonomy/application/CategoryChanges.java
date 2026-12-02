package com.grioteproject.platform.taxonomy.application;

/** A null field stays as it is; a blank description or colour clears it. */
public record CategoryChanges(String name, String description, String color) {
}

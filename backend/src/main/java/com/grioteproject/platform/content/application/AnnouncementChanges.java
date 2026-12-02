package com.grioteproject.platform.content.application;

/** A null field stays as it is. */
public record AnnouncementChanges(String title, String content, Boolean featured, Integer priority) {
}

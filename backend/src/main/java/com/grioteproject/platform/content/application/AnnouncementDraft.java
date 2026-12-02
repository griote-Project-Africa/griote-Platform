package com.grioteproject.platform.content.application;

/** What an admin gives to write an announcement; it starts as a draft. */
public record AnnouncementDraft(String title, String content, boolean featured, int priority) {
}

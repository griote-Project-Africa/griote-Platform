package com.grioteproject.platform.site.application;

import java.util.Map;

/** What one save of the editor changes: a new value by key, or null to bring the original back. */
public record SiteChanges(Map<String, String> entries) {
}

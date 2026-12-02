package com.grioteproject.platform.content.application;

import java.util.Collection;
import java.util.Map;

/** What the dashboards read about articles. */
public interface ContentStatistics {

    /** Titles of these articles in one query; unknown ids are absent. */
    Map<Long, String> articleTitles(Collection<Long> articleIds);
}

package com.grioteproject.platform.content.domain.model;

import java.util.regex.Pattern;

/** Estimated reading time of an article body, HTML or plain text, at about 200 words a minute. */
public final class ReadingTime {

    private static final int WORDS_PER_MINUTE = 200;
    private static final Pattern TAGS = Pattern.compile("<[^>]+>");
    private static final Pattern SPACES = Pattern.compile("\\s+");

    private ReadingTime() {
    }

    public static int minutes(String content) {
        if (content == null) return 1;
        String text = TAGS.matcher(content).replaceAll(" ").strip();
        long words = text.isEmpty() ? 0 : SPACES.split(text).length;
        return (int) Math.max(1, Math.ceil(words / (double) WORDS_PER_MINUTE));
    }
}

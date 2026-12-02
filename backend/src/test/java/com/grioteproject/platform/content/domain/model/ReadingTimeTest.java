package com.grioteproject.platform.content.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ReadingTimeTest {

    @Test
    @DisplayName("there is always at least one minute, whatever the content")
    void atLeastOneMinute() {
        assertThat(ReadingTime.minutes(null)).isEqualTo(1);
        assertThat(ReadingTime.minutes("")).isEqualTo(1);
        assertThat(ReadingTime.minutes("<p>Bonjour</p>")).isEqualTo(1);
    }

    @Test
    @DisplayName("markup is not read: 200 words a minute, rounded up")
    void roundsUp() {
        assertThat(ReadingTime.minutes("<p><strong>" + "mot ".repeat(200) + "</strong></p>")).isEqualTo(1);
        assertThat(ReadingTime.minutes("<p>" + "mot ".repeat(201) + "</p>")).isEqualTo(2);
        assertThat(ReadingTime.minutes("mot ".repeat(1000))).isEqualTo(5);
    }
}

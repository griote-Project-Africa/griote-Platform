package com.grioteproject.platform.shared.stats;

import com.grioteproject.platform.shared.exception.BadRequestException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TrendPeriodTest {

    @Test
    @DisplayName("a period is read case-insensitively and defaults to day")
    void parses() {
        assertThat(TrendPeriod.parse(null)).isEqualTo(TrendPeriod.DAY);
        assertThat(TrendPeriod.parse(" ")).isEqualTo(TrendPeriod.DAY);
        assertThat(TrendPeriod.parse("Week")).isEqualTo(TrendPeriod.WEEK);
        assertThat(TrendPeriod.parse("month").format()).isEqualTo("YYYY-MM");
    }

    @Test
    @DisplayName("an unknown period is refused rather than passed to SQL")
    void refuses() {
        assertThatThrownBy(() -> TrendPeriod.parse("year; DROP TABLE accounts")).isInstanceOf(BadRequestException.class);
    }
}

package com.grioteproject.platform.shared.stats;

import com.grioteproject.platform.shared.exception.BadRequestException;

import java.util.Locale;

/** The grain of a trend: one point per day, ISO week or month. The format is what PostgreSQL's to_char labels a point with. */
public enum TrendPeriod {
    DAY("YYYY-MM-DD"), WEEK("IYYY-IW"), MONTH("YYYY-MM");

    private final String format;

    TrendPeriod(String format) {
        this.format = format;
    }

    public String format() {
        return format;
    }

    /** Absent means day; anything but day, week or month is refused. */
    public static TrendPeriod parse(String raw) {
        if (raw == null || raw.isBlank()) return DAY;
        try {
            return valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException unknown) {
            throw new BadRequestException("Période invalide : " + raw + " (day, week ou month).");
        }
    }
}

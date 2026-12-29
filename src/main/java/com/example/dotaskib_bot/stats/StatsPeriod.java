package com.example.dotaskib_bot.stats;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Optional;

public enum StatsPeriod {
    WEEK("неделю", Duration.ofDays(7)),
    MONTH("месяц", Duration.ofDays(30));

    private final String label;
    private final Duration duration;

    StatsPeriod(String label, Duration duration) {
        this.label = label;
        this.duration = duration;
    }

    public String label() {
        return label;
    }

    public OffsetDateTime since() {
        return OffsetDateTime.now().minus(duration);
    }

    public static Optional<StatsPeriod> parse(String text) {
        return switch (text.toLowerCase()) {
            case "week", "неделя" -> Optional.of(WEEK);
            case "month", "месяц" -> Optional.of(MONTH);
            default -> Optional.empty();
        };
    }
}
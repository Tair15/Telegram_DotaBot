package com.example.dotaskib_bot.stats;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Игровой день: с 12:00 до 12:00 следующего дня, чтобы ночные игры не делились полуночью.
 * Матч относится к дню, в котором начался.
 *
 * @param to не включительно
 */
public record GameDay(ZonedDateTime from, ZonedDateTime to) {

    public static final ZoneId ZONE = ZoneId.of("Asia/Almaty");
    private static final LocalTime START = LocalTime.NOON;

    /** Игровой день, который идёт в указанный момент. */
    public static GameDay at(OffsetDateTime moment) {
        ZonedDateTime local = moment.atZoneSameInstant(ZONE);
        ZonedDateTime from = local.with(START);
        if (local.isBefore(from)) {
            from = from.minusDays(1);
        }
        return new GameDay(from, from.plusDays(1));
    }

    public GameDay previous() {
        return new GameDay(from.minusDays(1), from);
    }
}

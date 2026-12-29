package com.example.dotaskib_bot.match;

import org.junit.jupiter.api.Test;
import org.springframework.scheduling.support.CronExpression;

import java.time.LocalDateTime;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MatchPollingScheduleTest {

    private static LocalDateTime next(String after) {
        return Stream.of(MatchPollingJob.WEEKDAY_DAY, MatchPollingJob.WEEKDAY_EVENING, MatchPollingJob.WEEKEND)
                .map(cron -> CronExpression.parse(cron).next(LocalDateTime.parse(after)))
                .min(LocalDateTime::compareTo)
                .orElseThrow();
    }

    private static void assertNext(String after, String expected) {
        assertEquals(LocalDateTime.parse(expected), next(after));
    }

    @Test
    void weekdaysEveryTwoHoursUntilSix() {
        // 2026-12-29 — вторник
        assertNext("2026-12-29T02:45", "2026-12-29T03:00");
        assertNext("2026-12-29T03:00", "2026-12-29T05:00");
        assertNext("2026-12-29T15:00", "2026-12-29T17:00");
        assertNext("2026-12-29T17:00", "2026-12-29T18:00");
    }

    @Test
    void weekdayEveningsEveryFifteenMinutes() {
        assertNext("2026-12-29T18:00", "2026-12-29T18:15");
        assertNext("2026-12-29T23:45", "2026-12-30T00:00");
    }

    @Test
    void weekendsEveryFifteenMinutesAllDay() {
        assertNext("2027-01-02T10:00", "2027-01-02T10:15");
        assertNext("2027-01-03T23:45", "2027-01-04T00:00");
        assertNext("2027-01-04T03:00", "2027-01-04T05:00");
    }
}

package com.example.dotaskib_bot.notification;

import com.example.dotaskib_bot.stats.PlayerStats;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NotificationTextTest {

    private static PlayerStats stats(String name, int games, double k, double d, double a) {
        return new PlayerStats(name, games, 1, k, d, a, 1, 1, 0, 0);
    }

    @Test
    void tauntDependsOnScore() {
        assertEquals(Taunts.FEED, Taunts.optionsFor(0, 15, 3));
        assertEquals(Taunts.CARRIED, Taunts.optionsFor(20, 3, 5));
        assertEquals(Taunts.NO_KILLS, Taunts.optionsFor(0, 5, 10));
        assertEquals(Taunts.COMMON, Taunts.optionsFor(5, 7, 8));
    }

    @Test
    void stompNeedsManyKillsOrHighKda() {
        assertTrue(NotificationService.isStomp(20, 10, 0));
        assertTrue(NotificationService.isStomp(5, 0, 6));
        assertFalse(NotificationService.isStomp(12, 4, 10));
    }

    @Test
    void winStreakMilestones() {
        assertTrue(NotificationService.isWinStreakMilestone(3));
        assertTrue(NotificationService.isWinStreakMilestone(10));
        assertFalse(NotificationService.isWinStreakMilestone(4));
        assertFalse(NotificationService.isWinStreakMilestone(0));
        assertFalse(NotificationService.isWinStreakMilestone(-5));
    }

    @Test
    void titlesNeedCompetition() {
        assertTrue(Titles.award(List.of(stats("a", 5, 1, 1, 1), stats("b", 0, 0, 0, 0)), "недели").isEmpty());

        List<String> titles = Titles.award(
                List.of(stats("a", 9, 10, 5, 10), stats("b", 3, 2, 12, 5)), "недели");
        assertEquals(3, titles.size());
        assertTrue(titles.get(0).contains("недели: a ("));
        assertTrue(titles.get(1).contains("недели: a ("));
        assertTrue(titles.get(2).contains("недели: b ("));
    }
}

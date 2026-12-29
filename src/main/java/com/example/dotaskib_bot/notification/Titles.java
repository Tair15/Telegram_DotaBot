package com.example.dotaskib_bot.notification;

import com.example.dotaskib_bot.stats.PlayerStats;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

final class Titles {

    // по одной-двум играм средние показатели ничего не значат
    private static final int MIN_GAMES = 3;

    private Titles() {}

    /** @param period "недели" или "месяца" */
    static List<String> award(List<PlayerStats> stats, String period) {
        List<PlayerStats> played = stats.stream().filter(s -> s.games() > 0).toList();
        if (played.size() < 2) {
            return List.of(); // соревноваться не с кем
        }

        List<String> titles = new ArrayList<>();
        PlayerStats grinder = played.stream().max(Comparator.comparingInt(PlayerStats::games)).orElseThrow();
        titles.add("🎮 Еблан %s: %s (игр: %d)".formatted(period, grinder.nickname(), grinder.games()));

        List<PlayerStats> rated = played.stream().filter(s -> s.games() >= MIN_GAMES).toList();
        if (rated.size() >= 2) {
            PlayerStats carry = rated.stream().max(Comparator.comparingDouble(PlayerStats::kda)).orElseThrow();
            titles.add("👑 Керри %s: %s (KDA %.1f)".formatted(period, carry.nickname(), carry.kda()));

            PlayerStats feeder = rated.stream().filter(s -> s != carry)
                    .max(Comparator.comparingDouble(PlayerStats::avgDeaths)).orElseThrow();
            titles.add("💀 Фидер %s: %s (%.1f смертей за игру)".formatted(
                    period, feeder.nickname(), feeder.avgDeaths()));
        }
        return titles;
    }
}

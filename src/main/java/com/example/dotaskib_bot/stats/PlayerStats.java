package com.example.dotaskib_bot.stats;

/**
 * @param currentStreak серия на конец периода: положительная — победы, отрицательная — поражения
 * @param bestWinStreak самая длинная серия побед за период
 */
public record PlayerStats(
        String nickname,
        int games,
        int wins,
        double avgKills,
        double avgDeaths,
        double avgAssists,
        Integer topHeroId,
        long topHeroGames,
        int currentStreak,
        int bestWinStreak
) {
    public int losses() {
        return games - wins;
    }

    public double kda() {
        return (avgKills + avgAssists) / Math.max(avgDeaths, 1);
    }

    public int winrate() {
        return games == 0 ? 0 : Math.round(wins * 100f / games);
    }
}
package com.example.dotaskib_bot.stats;

import java.util.List;

public record PartyStats(
        List<String> nicknames,
        int games,
        int wins,
        int versus
) {
    public int losses() {
        return games - wins;
    }

    public int winrate() {
        return games == 0 ? 0 : Math.round(wins * 100f / games);
    }
}
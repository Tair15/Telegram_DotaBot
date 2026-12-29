package com.example.dotaskib_bot.match;

public final class MatchResults {

    private MatchResults() {}

    public static boolean isRadiant(MatchPlayer mp) {
        return mp.getPlayerSlot() < 128;
    }

    public static boolean isWin(MatchPlayer mp, Match match) {
        return isWin(mp.getPlayerSlot(), match.isRadiantWin());
    }

    static boolean isWin(int playerSlot, boolean radiantWin) {
        return (playerSlot < 128) == radiantWin;
    }
}
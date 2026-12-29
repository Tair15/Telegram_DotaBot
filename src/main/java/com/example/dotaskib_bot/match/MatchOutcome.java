package com.example.dotaskib_bot.match;

public record MatchOutcome(int playerSlot, boolean radiantWin) {

    public boolean won() {
        return MatchResults.isWin(playerSlot, radiantWin);
    }
}

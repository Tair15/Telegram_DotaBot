package com.example.dotaskib_bot.bet;

public record SettledVote(Long telegramUserId, String name, boolean predictedWin, Boolean won) {

    public boolean correct() {
        return won == predictedWin;
    }
}

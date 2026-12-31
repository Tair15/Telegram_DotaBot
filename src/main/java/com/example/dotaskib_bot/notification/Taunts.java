package com.example.dotaskib_bot.notification;

import com.example.dotaskib_bot.match.MatchPlayer;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

final class Taunts {

    static final List<String> FEED = List.of(
            "ублюдок",
            "фидер",
            "далбаебина");
    static final List<String> CARRIED = List.of(
            "команда хуйни, вопросов нет",
            "тима руинеров",
            "один в поле не воин");
    static final List<String> NO_KILLS = List.of(
            "ноль убийств, пиздец",
            "никого не обидел за всю игру");
    static final List<String> COMMON = List.of(
            "бывает",
            "следующая точно вин",
            "надо некст",
            "ахахаххахаха"
            );

    private Taunts() {}

    static String forLoss(MatchPlayer mp) {
        List<String> options = optionsFor(mp.getKills(), mp.getDeaths(), mp.getAssists());
        return options.get(ThreadLocalRandom.current().nextInt(options.size()));
    }

    static List<String> optionsFor(int kills, int deaths, int assists) {
        double kda = (kills + assists) / (double) Math.max(deaths, 1);
        if (deaths >= 10 && kda < 1.5) {
            return FEED;
        }
        if (kills >= 15 || kda >= 4) {
            return CARRIED;
        }
        return kills == 0 ? NO_KILLS : COMMON;
    }
}

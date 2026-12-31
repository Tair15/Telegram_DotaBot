package com.example.dotaskib_bot.match;

import com.example.dotaskib_bot.bet.BetService;
import com.example.dotaskib_bot.notification.NotificationService;
import com.example.dotaskib_bot.player.Player;
import com.example.dotaskib_bot.player.PlayerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
@Slf4j
public class MatchPollingJob {

    private final PlayerRepository playerRepository;
    private final MatchService matchService;
    private final NotificationService notificationService;
    private final BetService betService;

    static final String ZONE = "Asia/Almaty";
    // будни, 03:00–18:00: раз в 2 часа (3, 5, ..., 17)
    static final String WEEKDAY_DAY = "0 0 3-17/2 * * MON-FRI";
    // будни, 18:00–03:00: каждые 7 минут (:00, :07 ... :56)
    static final String WEEKDAY_EVENING = "0 0/7 0-2,18-23 * * MON-FRI";
    // выходные: каждые 7 минут (:00, :07 ... :56), с 05:00 до 12:00 не опрашиваем
    static final String WEEKEND = "0 0/7 0-4,12-23 * * SAT,SUN";

    // один раз при старте: догоняем всё, что пропустили, пока бот был выключен
    @Scheduled(initialDelay = 5_000)
    public void catchUp() {
        sync(matchService::syncHistory);
    }

    @Scheduled(cron = WEEKDAY_DAY, zone = ZONE)
    @Scheduled(cron = WEEKDAY_EVENING, zone = ZONE)
    @Scheduled(cron = WEEKEND, zone = ZONE)
    public void poll() {
        sync(matchService::syncMatches);
    }

    private void sync(Function<Player, List<MatchPlayer>> loader) {
        List<MatchPlayer> allNew = new ArrayList<>();

        // 1. синхронизируем всех игроков, собираем новые матчи в один список
        for (Player player : playerRepository.findAll()) {
            try {
                List<MatchPlayer> newMatches = loader.apply(player);
                if (!newMatches.isEmpty()) {
                    log.info("Игрок {}: новых матчей {}", player.getNickname(), newMatches.size());
                    allNew.addAll(newMatches);
                }
            } catch (Exception e) {
                log.error("Не удалось синхронизировать матчи игрока {}", player.getSteamAccountId(), e);
            }
        }

        try {
            betService.settle().forEach(a -> notificationService.send(a.telegramChatId(), a.text()));
        } catch (Exception e) {
            log.error("Не удалось подвести итоги ставок", e);
        }

        // 2. разом отправляем уведомления — так матчи пати сгруппируются
        if (allNew.isEmpty()) {
            return;
        }

        try {
            notificationService.notifyMatches(allNew);
        } catch (Exception e) {
            log.error("Не удалось отправить уведомления", e);
        }
    }
}
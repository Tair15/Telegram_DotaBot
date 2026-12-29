package com.example.dotaskib_bot.notification;

import com.example.dotaskib_bot.chat.Chat;
import com.example.dotaskib_bot.chat.ChatRepository;
import com.example.dotaskib_bot.player.Player;
import com.example.dotaskib_bot.player.PlayerService;
import com.example.dotaskib_bot.stats.PlayerStats;
import com.example.dotaskib_bot.stats.StatsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class StatsReportJob {

    private static final String ZONE = "Asia/Almaty";
    private static final ZoneId ZONE_ID = ZoneId.of(ZONE);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM");

    private final ChatRepository chatRepository;
    private final PlayerService playerService;
    private final StatsService statsService;
    private final NotificationService notificationService;

    /** Понедельник, 12:00 — за прошлую неделю (пн–вс). */
    @Scheduled(cron = "0 0 12 * * MON", zone = ZONE)
    public void weekly() {
        LocalDate to = LocalDate.now(ZONE_ID).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        sendReports("недели", to.minusWeeks(1), to);
    }

    /** Первое число, 12:05 — за прошлый календарный месяц. */
    @Scheduled(cron = "0 5 12 1 * *", zone = ZONE)
    public void monthly() {
        LocalDate to = LocalDate.now(ZONE_ID).withDayOfMonth(1);
        sendReports("месяца", to.minusMonths(1), to);
    }

    /** @param to не включительно */
    private void sendReports(String period, LocalDate from, LocalDate to) {
        for (Chat chat : chatRepository.findAll()) {
            // у групп id отрицательный, в личку итоги не шлём
            if (chat.getTelegramChatId() >= 0) {
                continue;
            }
            try {
                List<Player> players = playerService.findByTelegramChat(chat.getTelegramChatId());
                if (!players.isEmpty()) {
                    notificationService.send(chat.getTelegramChatId(), buildReport(period, players, from, to));
                }
            } catch (Exception e) {
                log.error("Не удалось отправить итоги в чат {}", chat.getTelegramChatId(), e);
            }
        }
    }

    private String buildReport(String period, List<Player> players, LocalDate from, LocalDate to) {
        StringBuilder sb = new StringBuilder("Итоги %s (%s – %s)".formatted(
                period, DATE.format(from), DATE.format(to.minusDays(1))));

        List<PlayerStats> stats = players.stream()
                .map(player -> statsService.playerStats(player,
                        from.atStartOfDay(ZONE_ID).toOffsetDateTime(),
                        to.atStartOfDay(ZONE_ID).toOffsetDateTime()))
                .sorted(Comparator.comparingInt(PlayerStats::games).reversed())
                .toList();
        stats.forEach(s -> sb.append("\n\n").append(formatPlayer(s)));

        List<String> titles = Titles.award(stats, period);
        if (!titles.isEmpty()) {
            sb.append("\n\n").append(String.join("\n", titles));
        }
        return sb.toString();
    }

    private String formatPlayer(PlayerStats s) {
        if (s.games() == 0) {
            return s.nickname() + " — не играл";
        }
        return """
                %s
                Игр: %d, %dW / %dL (%d%%)
                Средний KDA: %.1f/%.1f/%.1f""".formatted(
                s.nickname(), s.games(), s.wins(), s.losses(), s.winrate(),
                s.avgKills(), s.avgDeaths(), s.avgAssists());
    }
}

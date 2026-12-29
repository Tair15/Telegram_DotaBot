package com.example.dotaskib_bot.bot;

import com.example.dotaskib_bot.player.Player;
import com.example.dotaskib_bot.player.PlayerRepository;
import com.example.dotaskib_bot.player.PlayerService;
import com.example.dotaskib_bot.stats.PartyStats;
import com.example.dotaskib_bot.stats.PlayerStats;
import com.example.dotaskib_bot.stats.StatsPeriod;
import com.example.dotaskib_bot.stats.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Сравнение игроков чата: /top, /duo и /streak. */
@Component
@RequiredArgsConstructor
public class ChatStatsCommands {

    // по одной-двум играм винрейт и KDA ничего не значат
    private static final int MIN_GAMES = 3;

    private static final String TOP_USAGE = """
            Как пользоваться:
            /top — по винрейту за неделю
            /top kda — по KDA
            /top games — по числу игр
            /top kda month — за месяц""";

    private enum Order { WINRATE, KDA, GAMES }

    private final PlayerService playerService;
    private final PlayerRepository playerRepository;
    private final StatsService statsService;

    String top(IncomingMessage message, String args) {
        StatsPeriod period = StatsPeriod.WEEK;
        Order order = Order.WINRATE;

        for (String token : args.isBlank() ? new String[0] : args.trim().split("\\s+")) {
            Optional<StatsPeriod> parsedPeriod = StatsPeriod.parse(token);
            Optional<Order> parsedOrder = parseOrder(token);
            if (parsedPeriod.isEmpty() && parsedOrder.isEmpty()) {
                return TOP_USAGE;
            }
            period = parsedPeriod.orElse(period);
            order = parsedOrder.orElse(order);
        }

        StatsPeriod selectedPeriod = period;
        int minGames = order == Order.GAMES ? 1 : MIN_GAMES;
        List<PlayerStats> stats = playerService.findByTelegramChat(message.chatId()).stream()
                .map(player -> statsService.playerStats(player, selectedPeriod))
                .filter(s -> s.games() >= minGames)
                .sorted(comparator(order).reversed())
                .toList();
        if (stats.isEmpty()) {
            return "За " + period.label() + " нет никого, у кого игр хотя бы " + minGames;
        }

        StringBuilder sb = new StringBuilder("🏆 Топ чата за " + period.label() + title(order) + ":");
        for (int i = 0; i < stats.size(); i++) {
            PlayerStats s = stats.get(i);
            sb.append("\n%d. %s — %d%%, KDA %.1f, игр: %d".formatted(
                    i + 1, s.nickname(), s.winrate(), s.kda(), s.games()));
        }
        return sb.toString();
    }

    String duo(IncomingMessage message, String args) {
        Optional<StatsPeriod> period = args.isBlank()
                ? Optional.of(StatsPeriod.MONTH)
                : StatsPeriod.parse(args.trim());
        if (period.isEmpty()) {
            return "Как пользоваться: /duo — за месяц, /duo week — за неделю";
        }
        Optional<Player> me = playerRepository.findByTelegramUserId(message.userId());
        if (me.isEmpty()) {
            return "Сначала привяжи аккаунт: /link <id>";
        }

        List<PartyStats> duos = playerService.findByTelegramChat(message.chatId()).stream()
                .filter(other -> !other.getId().equals(me.get().getId()))
                .map(other -> statsService.partyStats(List.of(me.get(), other), period.get()))
                .filter(s -> s.games() > 0)
                .sorted(Comparator.comparingInt(PartyStats::winrate).thenComparingInt(PartyStats::games).reversed())
                .toList();
        if (duos.isEmpty()) {
            return "За " + period.get().label() + " ты ни с кем из чата не играл";
        }

        StringBuilder sb = new StringBuilder("👥 %s за %s, лучшие напарники сверху:".formatted(
                me.get().getNickname(), period.get().label()));
        for (PartyStats s : duos) {
            sb.append("\n%s — %d%% (%dW / %dL)".formatted(
                    s.nicknames().get(1), s.winrate(), s.wins(), s.losses()));
        }
        return sb.toString();
    }

    String streaks(IncomingMessage message) {
        OffsetDateTime now = OffsetDateTime.now();
        Map<Player, Integer> streaks = new HashMap<>();
        for (Player player : playerService.findByTelegramChat(message.chatId())) {
            int streak = statsService.streak(player.getId(), now);
            if (streak != 0) {
                streaks.put(player, streak);
            }
        }
        if (streaks.isEmpty()) {
            return "Пока нет ни одной сыгранной игры";
        }
        return streaks.entrySet().stream()
                .sorted(Map.Entry.<Player, Integer>comparingByValue().reversed())
                .map(e -> formatStreak(e.getKey().getNickname(), e.getValue()))
                .collect(Collectors.joining("\n"));
    }

    private String formatStreak(String nickname, int streak) {
        return streak > 0
                ? "🔥 %s — побед подряд: %d".formatted(nickname, streak)
                : "📉 %s — поражений подряд: %d".formatted(nickname, -streak);
    }

    private Optional<Order> parseOrder(String token) {
        return switch (token.toLowerCase(Locale.ROOT)) {
            case "winrate", "винрейт" -> Optional.of(Order.WINRATE);
            case "kda", "кда" -> Optional.of(Order.KDA);
            case "games", "игры" -> Optional.of(Order.GAMES);
            default -> Optional.empty();
        };
    }

    private Comparator<PlayerStats> comparator(Order order) {
        return switch (order) {
            case WINRATE -> Comparator.comparingInt(PlayerStats::winrate).thenComparingInt(PlayerStats::games);
            case KDA -> Comparator.comparingDouble(PlayerStats::kda);
            case GAMES -> Comparator.comparingInt(PlayerStats::games);
        };
    }

    private String title(Order order) {
        return switch (order) {
            case WINRATE -> " по винрейту";
            case KDA -> " по KDA";
            case GAMES -> " по числу игр";
        };
    }
}

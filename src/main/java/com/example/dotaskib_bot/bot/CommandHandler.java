package com.example.dotaskib_bot.bot;

import com.example.dotaskib_bot.config.BotProperties;
import com.example.dotaskib_bot.hero.HeroService;
import com.example.dotaskib_bot.match.MatchService;
import com.example.dotaskib_bot.player.LinkResult;
import com.example.dotaskib_bot.player.Player;
import com.example.dotaskib_bot.player.PlayerRepository;
import com.example.dotaskib_bot.player.PlayerService;
import com.example.dotaskib_bot.stats.PartyStats;
import com.example.dotaskib_bot.stats.PlayerStats;
import com.example.dotaskib_bot.stats.StatsPeriod;
import com.example.dotaskib_bot.stats.StatsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CommandHandler {

    private static final String HELP = """
            Начать: /link 282904322 — привязать аккаунт (число — твой айди в доте, он же Friend ID)

            📊 Статистика
            /stat — твоя за неделю
            /stat month — за месяц
            /stat @user — другого игрока
            /stat month @user1 @user2 — игры в пати
            /top — топ чата по винрейту
            /top kda month — по KDA за месяц (ещё есть games)
            /duo — с кем лучше всего играется
            /streak — винстрики и лузстрики чата

            🎮 Пати и ставки
            /fullparty — позвать всех в доту
            /bet @user — ставка на следующую игру
            /bets — лучшие прогнозисты

            ⚙️ Настройки
            /players — кто привязан в этом чате
            /mute — не писать сюда о твоих играх
            /unmute — снова писать
            /unlink — отвязать аккаунт""";

    private static final String STAT_USAGE = """
            Как пользоваться:
            /stat — твоя статистика за неделю
            /stat month — за месяц
            /stat @user — статистика другого игрока
            /stat month @user1 @user2 — игры в пати""";

    private final PlayerService playerService;
    private final PlayerRepository playerRepository;
    private final StatsService statsService;
    private final MatchService matchService;
    private final BotProperties botProperties;
    private final HeroService heroService;
    private final ChatStatsCommands chatStatsCommands;
    private final PartyMessages partyMessages;
    private final BetMessages betMessages;

    /** Пустой результат — отвечать не нужно. */
    public Optional<Reply> handle(IncomingMessage message) {
        String[] parts = message.text().trim().split("\\s+", 2);
        String[] commandParts = parts[0].split("@", 2);

        if (message.isGroup() && !parts[0].startsWith("/")) {
            return Optional.empty();
        }
        if (commandParts.length > 1 && !commandParts[1].equalsIgnoreCase(botProperties.username())) {
            return Optional.empty(); // команда другому боту
        }

        String command = commandParts[0].toLowerCase(Locale.ROOT);
        String args = parts.length > 1 ? parts[1] : "";

        playerService.refreshUsername(message.userId(), message.username());

        Reply reply = switch (command) {
            case "/start" -> Reply.plain("Салам");
            case "/help" -> Reply.plain(HELP);
            case "/link" -> Reply.plain(handleLink(message, args));
            case "/players" -> Reply.plain(handlePlayers(message));
            case "/stat", "/stats" -> Reply.plain(handleStats(message, args));
            case "/top" -> Reply.plain(chatStatsCommands.top(message, args));
            case "/duo" -> Reply.plain(chatStatsCommands.duo(message, args));
            case "/streak", "/streaks" -> Reply.plain(chatStatsCommands.streaks(message));
            case "/mute" -> Reply.plain(handleMute(message, true));
            case "/unmute" -> Reply.plain(handleMute(message, false));
            case "/unlink" -> Reply.plain(handleUnlink(message, args));
            case "/fullparty" -> partyMessages.start(message.chatId());
            case "/bet" -> betMessages.open(message, args);
            case "/bets" -> betMessages.leaderboard(message.chatId());
            default -> message.isGroup() ? null : Reply.plain("не понял");
        };
        return Optional.ofNullable(reply);
    }

    private String handleLink(IncomingMessage message, String args) {
        long accountId;
        try {
            accountId = Long.parseLong(args);
        } catch (NumberFormatException e) {
            return "нужно написать числовой айди, пример </link 282904322>";
        }
        LinkResult result = playerService.link(message, accountId);
        if (result.newPlayer() == null) {
            return result.message();
        }
        return result.message() + "\n" + loadMatches(result.newPlayer());
    }

    // Вызывается после коммита привязки: если OpenDota упадёт, игрок останется привязан,
    // а матчи позже подтянет MatchPollingJob
    private String loadMatches(Player player) {
        try {
            int count = matchService.syncHistory(player).size();
            return count == 0 ? "матчей за месяц не нашел" : "подтянул матчи за месяц: " + count;
        } catch (Exception e) {
            log.error("Не удалось подтянуть матчи нового игрока {}", player.getSteamAccountId(), e);
            return "матчи пока не подтянулись, попробую позже";
        }
    }

    private String handlePlayers(IncomingMessage message) {
        List<Player> players = playerService.findByTelegramChat(message.chatId());
        if (players.isEmpty()) {
            return "В этом чате пока никто не привязан: /link <id>";
        }
        StringBuilder sb = new StringBuilder("Привязаны в этом чате:");
        for (Player player : players) {
            sb.append("\n").append(player.getNickname()).append(" — ").append(player.getSteamAccountId());
        }
        return sb.toString();
    }

    private String handleUnlink(IncomingMessage message, String args) {
        Optional<Player> player = playerRepository.findByTelegramUserId(message.userId());
        if (player.isEmpty()) {
            return "У тебя и так ничего не привязано";
        }
        String nickname = player.get().getNickname();
        if (!args.trim().equalsIgnoreCase("да")) {
            return "Отвяжу " + nickname + " во всех чатах и удалю его статистику. Если точно, напиши: /unlink да";
        }
        playerService.unlink(player.get());
        return "отвязал " + nickname;
    }

    private String handleMute(IncomingMessage message, boolean muted) {
        if (!playerService.setMuted(message.chatId(), message.userId(), muted)) {
            return "Ты не привязан в этом чате: /link <id>";
        }
        return muted
                ? "Больше не пишу сюда о твоих играх. Вернуть: /unmute"
                : "Снова пишу сюда о твоих играх";
    }

    private String handleStats(IncomingMessage message, String args) {
        StatsPeriod period = StatsPeriod.WEEK;
        List<String> mentions = new ArrayList<>();

        if (!args.isBlank()) {
            for (String token : args.split("\\s+")) {
                if (token.startsWith("@")) {
                    mentions.add(token.substring(1));
                } else {
                    Optional<StatsPeriod> parsed = StatsPeriod.parse(token);
                    if (parsed.isEmpty()) {
                        return STAT_USAGE;
                    }
                    period = parsed.get();
                }
            }
        }
        StatsPeriod selectedPeriod = period;

        if (mentions.isEmpty()) {
            return playerRepository.findByTelegramUserId(message.userId())
                    .map(me -> formatPlayer(statsService.playerStats(me, selectedPeriod), selectedPeriod))
                    .orElse("Сначала привяжи аккаунт: /link <id>");
        }

        List<Player> players = new ArrayList<>();
        for (String username : mentions) {
            Optional<Player> player = playerRepository.findByTelegramUsernameIgnoreCase(username);
            if (player.isEmpty()) {
                return "@" + username + " ещё не привязал аккаунт";
            }
            players.add(player.get());
        }

        if (players.size() == 1) {
            return formatPlayer(statsService.playerStats(players.get(0), period), period);
        }
        return formatParty(statsService.partyStats(players, period), period);
    }

    private String formatPlayer(PlayerStats s, StatsPeriod period) {
        if (s.games() == 0) {
            return s.nickname() + " за " + period.label() + " не играл";
        }
        String text = """
                %s за %s:
                Игр: %d, %dW / %dL (%d%%)
                Средний KDA: %.1f/%.1f/%.1f""".formatted(
                s.nickname(), period.label(),
                s.games(), s.wins(), s.losses(), s.winrate(),
                s.avgKills(), s.avgDeaths(), s.avgAssists());

        if (s.topHeroId() != null) {
            text += "\nЧаще всего: %s (игр: %d)".formatted(heroService.name(s.topHeroId()), s.topHeroGames());
        }
        if (s.currentStreak() != 0) {
            text += s.currentStreak() > 0
                    ? "\nСейчас побед подряд: " + s.currentStreak()
                    : "\nСейчас поражений подряд: " + -s.currentStreak();
        }
        text += "\nЛучший винстрик за " + period.label() + ": " + s.bestWinStreak();
        return text;
    }

    private String formatParty(PartyStats s, StatsPeriod period) {
        String names = String.join(" + ", s.nicknames());
        if (s.games() == 0 && s.versus() == 0) {
            return names + " за " + period.label() + " вместе не играли";
        }
        String text = """
                %s за %s:
                Игр вместе: %d, %dW / %dL (%d%%)""".formatted(
                names, period.label(),
                s.games(), s.wins(), s.losses(), s.winrate());

        if (s.versus() > 0) {
            text += "\nПротив друг друга: " + s.versus() + " 🤝";
        }
        return text;
    }
}
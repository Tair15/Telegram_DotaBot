package com.example.dotaskib_bot.notification;

import com.example.dotaskib_bot.chat.Chat;
import com.example.dotaskib_bot.chat.ChatMemberRepository;
import com.example.dotaskib_bot.chat.ChatRepository;
import com.example.dotaskib_bot.hero.HeroService;
import com.example.dotaskib_bot.match.Match;
import com.example.dotaskib_bot.match.MatchPlayer;
import com.example.dotaskib_bot.match.MatchRepository;
import com.example.dotaskib_bot.match.MatchResults;
import com.example.dotaskib_bot.player.Player;
import com.example.dotaskib_bot.player.PlayerRepository;
import com.example.dotaskib_bot.stats.StatsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    // считается от начала матча: покрывает простой бота и паузы в опросе,
    // но не даёт завалить чат, если разом загрузилась старая история
    private static final Duration MAX_MATCH_AGE = Duration.ofHours(24);

    private static final int MIN_STREAK = 3;

    private final TelegramClient telegramClient;
    private final MatchRepository matchRepository;
    private final PlayerRepository playerRepository;
    private final ChatMemberRepository chatMemberRepository;
    private final ChatRepository chatRepository;
    private final StatsService statsService;
    private final HeroService heroService;

    public void notifyMatches(List<MatchPlayer> newMatchPlayers) {
        Set<Long> playerIds = newMatchPlayers.stream()
                .map(mp -> mp.getId().getPlayerId())
                .collect(Collectors.toSet());
        Map<Long, Player> playersById = playerRepository.findAllById(playerIds).stream()
                .collect(Collectors.toMap(Player::getId, Function.identity()));

        Map<Long, List<MatchPlayer>> byMatch = newMatchPlayers.stream()
                .collect(Collectors.groupingBy(
                        mp -> mp.getId().getMatchId(), TreeMap::new, Collectors.toList())); // по порядку игр

        OffsetDateTime cutoff = OffsetDateTime.now().minus(MAX_MATCH_AGE);

        for (Map.Entry<Long, List<MatchPlayer>> entry : byMatch.entrySet()) {
            Optional<Match> optionalMatch = matchRepository.findById(entry.getKey());
            if (optionalMatch.isEmpty()) {
                continue;
            }
            Match match = optionalMatch.get();

            if (match.getStartTime().isBefore(cutoff)) {
                continue;
            }

            Map<Long, List<String>> lossesByChat = new LinkedHashMap<>();
            Map<Long, List<String>> winsByChat = new LinkedHashMap<>();

            for (MatchPlayer mp : entry.getValue()) {
                Long playerId = mp.getId().getPlayerId();
                int streak = statsService.streak(playerId, match.getStartTime());
                String name = nickname(playersById.get(playerId));

                if (!MatchResults.isWin(mp, match)) {
                    addLine(lossesByChat, playerId, lossText(name, mp, streak));
                } else {
                    addLine(winsByChat, playerId, winText(name, mp, streak));
                }
            }

            // одно сообщение на матч в каждый чат
            lossesByChat.forEach((chatId, lines) -> send(chatId, "LOSE\n" + String.join("\n", lines)));
            winsByChat.forEach((chatId, lines) -> send(chatId, "WIN\n" + String.join("\n", lines)));
        }
    }

    private void addLine(Map<Long, List<String>> linesByChat, Long playerId, String line) {
        for (Long chatId : findTelegramChatIds(playerId)) {
            linesByChat.computeIfAbsent(chatId, k -> new ArrayList<>()).add(line);
        }
    }

    private String lossText(String name, MatchPlayer mp, int streak) {
        String text = "%s — %d/%d/%d на %s, %s".formatted(
                name, mp.getKills(), mp.getDeaths(), mp.getAssists(),
                heroService.name(mp.getHeroId()), Taunts.forLoss(mp));
        if (-streak >= MIN_STREAK) {
            text += "\n📉 Поражений подряд: %d, заберите у него мышку".formatted(-streak);
        }
        return text;
    }

    private String winText(String name, MatchPlayer mp, int streak) {
        String format = isStomp(mp.getKills(), mp.getDeaths(), mp.getAssists())
                ? "💪 %s разнёс: %d/%d/%d на %s"
                : "%s — %d/%d/%d на %s";
        String text = format.formatted(
                name, mp.getKills(), mp.getDeaths(), mp.getAssists(), heroService.name(mp.getHeroId()));
        if (isWinStreakMilestone(streak)) {
            text += "\n🔥 Побед подряд: %d, не трогайте его".formatted(streak);
        }
        return text;
    }

    static boolean isStomp(int kills, int deaths, int assists) {
        return kills >= 20 || (kills + assists) / (double) Math.max(deaths, 1) >= 10;
    }

    // 3, 5, 10, 15... — чтобы не хвалить за серию после каждой победы
    static boolean isWinStreakMilestone(int streak) {
        return streak == MIN_STREAK || (streak > 0 && streak % 5 == 0);
    }

    private String nickname(Player player) {
        return player != null ? player.getNickname() : "Кто-то";
    }

    private List<Long> findTelegramChatIds(Long playerId) {
        List<Long> chatIds = chatMemberRepository.findByIdPlayerId(playerId).stream()
                .filter(member -> !member.isMuted())
                .map(member -> member.getId().getChatId())
                .toList();

        return chatRepository.findAllById(chatIds).stream()
                .map(Chat::getTelegramChatId)
                .toList();
    }

    public void send(Long telegramChatId, String text) {
        SendMessage message = SendMessage.builder()
                .chatId(telegramChatId)
                .text(text)
                .build();
        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            log.error("Не удалось отправить уведомление в чат {}", telegramChatId, e);
        }
    }
}

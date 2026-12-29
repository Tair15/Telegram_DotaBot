package com.example.dotaskib_bot.bot;

import com.example.dotaskib_bot.bet.Bet;
import com.example.dotaskib_bot.bet.BetScore;
import com.example.dotaskib_bot.bet.BetService;
import com.example.dotaskib_bot.bet.BetVote;
import com.example.dotaskib_bot.player.Player;
import com.example.dotaskib_bot.player.PlayerRepository;
import com.example.dotaskib_bot.player.PlayerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;

import java.util.List;
import java.util.Optional;

/** Ставки на следующую игру: сообщение с кнопками, нажатия и таблица очков. */
@Component
@RequiredArgsConstructor
public class BetMessages {

    static final String PREFIX = "bet:";

    private final BetService betService;
    private final PlayerService playerService;
    private final PlayerRepository playerRepository;

    Reply open(IncomingMessage message, String args) {
        String username = args.trim().replaceFirst("^@", "");
        Optional<Player> found = username.isEmpty()
                ? playerRepository.findByTelegramUserId(message.userId())
                : playerRepository.findByTelegramUsernameIgnoreCase(username);

        boolean inChat = found.isPresent() && playerService.findByTelegramChat(message.chatId()).stream()
                .anyMatch(p -> p.getId().equals(found.get().getId()));
        if (!inChat) {
            return Reply.plain(username.isEmpty()
                    ? "Сначала привяжи аккаунт в этом чате: /link <id>. Или поставь на другого: /bet @user"
                    : "@" + username + " не привязан в этом чате");
        }

        Player player = found.get();
        Optional<Bet> bet = betService.open(message.chatId(), player);
        if (bet.isEmpty()) {
            return Reply.plain("На " + player.getNickname() + " ставки уже принимаются, ищи сообщение выше");
        }
        return render(bet.get().getId(), player, List.of());
    }

    CallbackResult vote(long chatId, long userId, String name, String data) {
        String[] parts = data.split(":");
        long betId = Long.parseLong(parts[0]);
        boolean predictedWin = parts[1].equals("win");

        return switch (betService.vote(betId, chatId, userId, name, predictedWin)) {
            case CLOSED -> CallbackResult.toast("Эта ставка уже закрыта");
            case OWN_GAME -> CallbackResult.toast("На себя ставить нельзя");
            case ALREADY_VOTED -> CallbackResult.toast("Ты уже поставил, передумать нельзя");
            case ACCEPTED -> new CallbackResult(
                    "Принял: " + (predictedWin ? "победа" : "поражение"),
                    betService.player(betId)
                            .map(player -> render(betId, player, betService.votes(betId)))
                            .orElse(null),
                    null);
        };
    }

    Reply leaderboard(long chatId) {
        List<BetScore> scores = betService.leaderboard(chatId);
        if (scores.isEmpty()) {
            return Reply.plain("Сыгравших ставок пока нет. Начать: /bet @user");
        }
        StringBuilder sb = new StringBuilder("🎲 Лучшие прогнозисты:");
        for (int i = 0; i < scores.size(); i++) {
            BetScore s = scores.get(i);
            sb.append("\n%d. %s — очков: %d (ставок: %d)".formatted(i + 1, s.name(), s.points(), s.total()));
        }
        return Reply.plain(sb.toString());
    }

    private Reply render(long betId, Player player, List<BetVote> votes) {
        long wins = votes.stream().filter(BetVote::isPredictedWin).count();
        String text = """
                🎲 Выиграет ли %s следующую игру?
                Считаются ставки, сделанные до её начала.

                Победа: %d, поражение: %d""".formatted(player.getNickname(), wins, votes.size() - wins);
        return Reply.plain(text).withKeyboard(new InlineKeyboardMarkup(List.of(new InlineKeyboardRow(
                button("🏆 Победа", betId + ":win"), button("💀 Поражение", betId + ":lose")))));
    }

    private InlineKeyboardButton button(String text, String data) {
        return InlineKeyboardButton.builder().text(text).callbackData(PREFIX + data).build();
    }
}

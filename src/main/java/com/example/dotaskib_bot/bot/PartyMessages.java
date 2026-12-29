package com.example.dotaskib_bot.bot;

import com.example.dotaskib_bot.party.PartyChoice;
import com.example.dotaskib_bot.party.PartyService;
import com.example.dotaskib_bot.party.PartyVote;
import com.example.dotaskib_bot.player.Player;
import com.example.dotaskib_bot.player.PlayerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/** Сбор фулл пати: сообщение с кнопками и обработка нажатий. */
@Component
@RequiredArgsConstructor
public class PartyMessages {

    static final String PREFIX = "party:";
    private static final int PARTY_SIZE = 5;

    private final PlayerService playerService;
    private final PartyService partyService;

    Reply start(long chatId) {
        return playerService.findByTelegramChat(chatId).isEmpty()
                ? Reply.plain("В этом чате пока никто не привязан: /link <id>")
                : render(chatId, List.of());
    }

    CallbackResult vote(long chatId, int messageId, long userId, String name, String data) {
        PartyChoice choice = PartyChoice.valueOf(data);
        if (!partyService.vote(chatId, messageId, userId, name, choice)) {
            return CallbackResult.toast("Уже записал");
        }

        List<PartyVote> votes = partyService.votes(chatId, messageId);
        List<PartyVote> going = votes.stream().filter(v -> v.getChoice() == PartyChoice.GO).toList();
        Reply announcement = choice == PartyChoice.GO && going.size() == PARTY_SIZE
                ? Reply.html("🎉 Набралось пятеро, заходим!\n" + going.stream()
                        .map(v -> mention(v.getId().getTelegramUserId(), v.getName()))
                        .collect(Collectors.joining("\n")))
                : null;
        return new CallbackResult(choice.label(), render(chatId, votes), announcement);
    }

    private Reply render(long chatId, List<PartyVote> votes) {
        StringBuilder sb = new StringBuilder("фул пати доту ща\n");
        sb.append(playerService.findByTelegramChat(chatId).stream()
                .map(this::mention)
                .collect(Collectors.joining("\n")));

        for (PartyChoice choice : PartyChoice.values()) {
            List<String> names = votes.stream()
                    .filter(v -> v.getChoice() == choice)
                    .map(v -> escape(v.getName()))
                    .toList();
            if (!names.isEmpty()) {
                sb.append("\n\n%s (%d): %s".formatted(choice.label(), names.size(), String.join(", ", names)));
            }
        }
        return Reply.html(sb.toString()).withKeyboard(keyboard());
    }

    private InlineKeyboardMarkup keyboard() {
        return new InlineKeyboardMarkup(List.of(new InlineKeyboardRow(Arrays.stream(PartyChoice.values())
                .map(choice -> InlineKeyboardButton.builder()
                        .text(choice.label())
                        .callbackData(PREFIX + choice.name())
                        .build())
                .toList())));
    }

    private String mention(Player player) {
        String name = player.getNickname() == null || player.getNickname().isBlank()
                ? "Игрок " + player.getSteamAccountId()
                : player.getNickname();
        return mention(player.getTelegramUserId(), name);
    }

    // Упоминание по id работает и у тех, у кого нет username
    private String mention(long telegramUserId, String name) {
        return "<a href=\"tg://user?id=%d\">%s</a>".formatted(telegramUserId, escape(name));
    }

    private String escape(String text) {
        return HtmlUtils.htmlEscape(text, "UTF-8");
    }
}

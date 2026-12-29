package com.example.dotaskib_bot.bot;

import com.example.dotaskib_bot.config.BotProperties;
import com.example.dotaskib_bot.hero.HeroService;
import com.example.dotaskib_bot.match.MatchService;
import com.example.dotaskib_bot.player.PlayerRepository;
import com.example.dotaskib_bot.player.PlayerService;
import com.example.dotaskib_bot.player.LinkResult;
import com.example.dotaskib_bot.stats.StatsService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CommandHandlerTest {

    private static final long GROUP = -100;
    private static final long PRIVATE = 100;

    private final PlayerService playerService = mock(PlayerService.class);
    private final CommandHandler handler = new CommandHandler(playerService, mock(PlayerRepository.class),
            mock(StatsService.class), mock(MatchService.class), new BotProperties("token", "DotaSkib_bot"),
            mock(HeroService.class), mock(ChatStatsCommands.class), mock(PartyMessages.class), mock(BetMessages.class));

    private Optional<String> send(long chatId, String text) {
        return handler.handle(new IncomingMessage(chatId, "chat", 1, "user", text)).map(Reply::text);
    }

    @Test
    void silentInGroupOnForeignMessages() {
        assertEquals(Optional.empty(), send(GROUP, "го в доту"));
        assertEquals(Optional.empty(), send(GROUP, "/unknown"));
        assertEquals(Optional.empty(), send(GROUP, "/start@other_bot"));
    }

    @Test
    void answersOwnCommandsInGroup() {
        when(playerService.link(any(), eq(186345385L))).thenReturn(new LinkResult("привязал", null));

        assertEquals(Optional.of("привязал"), send(GROUP, "/link 186345385"));
        assertEquals(Optional.of("привязал"), send(GROUP, "/link@DotaSkib_bot 186345385"));
        assertEquals(Optional.of("Салам"), send(GROUP, "/start@dotaskib_bot"));
    }

    @Test
    void helpListsCommands() {
        String help = send(GROUP, "/help").orElseThrow();
        for (String command : new String[]{"/link", "/stat", "/top", "/duo", "/streak", "/fullparty",
                "/bet", "/bets", "/players", "/mute", "/unmute", "/unlink"}) {
            assertTrue(help.contains(command + " "), command);
        }
    }

    @Test
    void stillAnswersUnknownTextInPrivate() {
        assertEquals(Optional.of("не понял"), send(PRIVATE, "привет"));
    }
}

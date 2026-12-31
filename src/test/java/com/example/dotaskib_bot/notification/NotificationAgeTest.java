package com.example.dotaskib_bot.notification;

import com.example.dotaskib_bot.chat.Chat;
import com.example.dotaskib_bot.chat.ChatMember;
import com.example.dotaskib_bot.chat.ChatMemberId;
import com.example.dotaskib_bot.chat.ChatMemberRepository;
import com.example.dotaskib_bot.chat.ChatRepository;
import com.example.dotaskib_bot.hero.HeroService;
import com.example.dotaskib_bot.match.Match;
import com.example.dotaskib_bot.match.MatchPlayer;
import com.example.dotaskib_bot.match.MatchPlayerId;
import com.example.dotaskib_bot.match.MatchRepository;
import com.example.dotaskib_bot.player.PlayerRepository;
import com.example.dotaskib_bot.stats.StatsService;
import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NotificationAgeTest {

    private final TelegramClient telegram = mock(TelegramClient.class);

    @Test
    void notifiesAboutMatchPlayedWhileBotWasDown() throws Exception {
        notifyAboutMatchStartedHoursAgo(12);
        verify(telegram).execute(any(SendMessage.class));
    }

    @Test
    void skipsOldHistory() throws Exception {
        notifyAboutMatchStartedHoursAgo(25);
        verify(telegram, never()).execute(any(SendMessage.class));
    }

    private void notifyAboutMatchStartedHoursAgo(int hours) {
        MatchRepository matches = mock(MatchRepository.class);
        ChatMemberRepository members = mock(ChatMemberRepository.class);
        ChatRepository chats = mock(ChatRepository.class);

        Match match = new Match();
        match.setId(1L);
        match.setStartTime(OffsetDateTime.now().minusHours(hours));
        when(matches.findById(1L)).thenReturn(Optional.of(match));

        ChatMember member = new ChatMember();
        member.setId(new ChatMemberId(10L, 2L));
        when(members.findByIdPlayerId(2L)).thenReturn(List.of(member));

        Chat chat = new Chat();
        chat.setTelegramChatId(100L);
        when(chats.findAllById(any())).thenReturn(List.of(chat));

        MatchPlayer mp = new MatchPlayer();
        mp.setId(new MatchPlayerId(1L, 2L));

        new NotificationService(telegram, matches, mock(PlayerRepository.class), members, chats,
                mock(StatsService.class), mock(HeroService.class)).notifyMatches(List.of(mp));
    }
}

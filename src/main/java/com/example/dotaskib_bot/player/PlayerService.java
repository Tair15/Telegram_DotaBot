package com.example.dotaskib_bot.player;

import com.example.dotaskib_bot.bot.IncomingMessage;
import com.example.dotaskib_bot.chat.*;
import com.example.dotaskib_bot.opendota.OpenDotaClient;
import com.example.dotaskib_bot.opendota.OpenDotaProfile;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PlayerService {
    private final PlayerRepository playerRepository;
    private final ChatRepository chatRepository;
    private final ChatMemberRepository chatMemberRepository;
    private final OpenDotaClient openDotaClient;

    @Transactional
    public String link(IncomingMessage incomingMessage, long accountId) {
        Optional<Player> existing = playerRepository.findBySteamAccountId(accountId);
        Player player;

        if (existing.isPresent()) {
            player = existing.get();
        } else {
            Optional<OpenDotaProfile> profile = openDotaClient.findPlayer(accountId);
            if (profile.isEmpty()) {
                return "не нашел такого игрока";
            }
            Player newPlayer = new Player();
            newPlayer.setNickname(profile.get().username());
            newPlayer.setSteamAccountId(accountId);
            newPlayer.setTelegramUserId(incomingMessage.userId());

            Optional<Player> telegramLinked = playerRepository.findByTelegramUserId(newPlayer.getTelegramUserId());

            if (telegramLinked.isPresent()) {
                return "У тебя уже привязан аккаунт " + telegramLinked.get().getNickname();
            }

            player = playerRepository.save(newPlayer);
        }

        Chat chat = chatRepository.findByTelegramChatId(incomingMessage.chatId())
                .orElseGet(() -> {
                    Chat newChat = new Chat();
                    newChat.setTelegramChatId(incomingMessage.chatId());
                    newChat.setTitle(incomingMessage.chatTitle());
                    return chatRepository.save(newChat);
                });

        ChatMemberId memberId = new ChatMemberId(chat.getId(), player.getId());

        if (chatMemberRepository.existsById(memberId)) {
            return "уже привязан";
        }

        ChatMember newMember = new ChatMember();
        newMember.setId(memberId);
        chatMemberRepository.save(newMember);

        return "привязал " + player.getNickname();
    }
}
package com.example.dotaskib_bot.player;

import com.example.dotaskib_bot.bot.IncomingMessage;
import com.example.dotaskib_bot.chat.*;
import com.example.dotaskib_bot.opendota.OpenDotaClient;
import com.example.dotaskib_bot.opendota.OpenDotaProfile;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PlayerService {
    private final PlayerRepository playerRepository;
    private final ChatRepository chatRepository;
    private final ChatMemberRepository chatMemberRepository;
    private final OpenDotaClient openDotaClient;

    @Transactional
    public LinkResult link(IncomingMessage incomingMessage, long accountId) {
        Optional<Player> existing = playerRepository.findBySteamAccountId(accountId);
        Player player;

        if (existing.isPresent()) {
            player = existing.get();
        } else {
            Optional<OpenDotaProfile> profile = openDotaClient.findPlayer(accountId);
            if (profile.isEmpty()) {
                return LinkResult.of("не нашел такого игрока");
            }
            Player newPlayer = new Player();
            newPlayer.setNickname(profile.get().username());
            newPlayer.setSteamAccountId(accountId);
            newPlayer.setTelegramUserId(incomingMessage.userId());
            newPlayer.setTelegramUsername(incomingMessage.username());

            Optional<Player> telegramLinked = playerRepository.findByTelegramUserId(newPlayer.getTelegramUserId());

            if (telegramLinked.isPresent()) {
                return LinkResult.of("У тебя уже привязан аккаунт " + telegramLinked.get().getNickname());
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
            return LinkResult.of("уже привязан");
        }

        ChatMember newMember = new ChatMember();
        newMember.setId(memberId);
        chatMemberRepository.save(newMember);

        return new LinkResult("привязал " + player.getNickname(), existing.isPresent() ? null : player);
    }

    @Transactional
    public void refreshUsername(long telegramUserId, String username) {
        if (username != null) {
            // username мог перейти от другого игрока: у прежнего владельца он уже неактуален
            playerRepository.findAllByTelegramUsernameIgnoreCase(username).stream()
                    .filter(other -> !Objects.equals(other.getTelegramUserId(), telegramUserId))
                    .forEach(other -> other.setTelegramUsername(null));
        }
        playerRepository.findByTelegramUserId(telegramUserId)
                .ifPresent(player -> player.setTelegramUsername(username));
    }

    /** @return false, если игрок не привязан в этом чате */
    @Transactional
    public boolean setMuted(long telegramChatId, long telegramUserId, boolean muted) {
        Optional<Chat> chat = chatRepository.findByTelegramChatId(telegramChatId);
        Optional<Player> player = playerRepository.findByTelegramUserId(telegramUserId);
        if (chat.isEmpty() || player.isEmpty()) {
            return false;
        }
        Optional<ChatMember> member = chatMemberRepository.findById(
                new ChatMemberId(chat.get().getId(), player.get().getId()));
        member.ifPresent(m -> m.setMuted(muted));
        return member.isPresent();
    }

    /** Матчи, ставки и участие в чатах удаляются каскадом в базе. */
    @Transactional
    public void unlink(Player player) {
        playerRepository.deleteById(player.getId());
    }

    @Transactional(readOnly = true)
    public List<Player> findByTelegramChat(long telegramChatId) {
        return chatRepository.findByTelegramChatId(telegramChatId)
                .map(chat -> chatMemberRepository.findByIdChatId(chat.getId()).stream()
                        .map(member -> member.getId().getPlayerId())
                        .toList())
                .map(playerRepository::findAllById)
                .orElse(List.of());
    }
}

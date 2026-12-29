package com.example.dotaskib_bot.chat;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChatMemberRepository extends JpaRepository<ChatMember,ChatMemberId> {
    List<ChatMember> findByIdPlayerId(Long playerId);
    List<ChatMember> findByIdChatId(Long chatId);
}

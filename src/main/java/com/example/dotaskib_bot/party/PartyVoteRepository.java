package com.example.dotaskib_bot.party;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PartyVoteRepository extends JpaRepository<PartyVote, PartyVoteId> {
    List<PartyVote> findByIdTelegramChatIdAndIdMessageIdOrderByVotedAt(Long telegramChatId, Integer messageId);
}

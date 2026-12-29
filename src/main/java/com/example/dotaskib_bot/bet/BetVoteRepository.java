package com.example.dotaskib_bot.bet;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BetVoteRepository extends JpaRepository<BetVote, BetVoteId> {
    List<BetVote> findByIdBetIdOrderByVotedAt(Long betId);

    @Query("""
            select new com.example.dotaskib_bot.bet.SettledVote(v.id.telegramUserId, v.name, v.predictedWin, b.won)
            from BetVote v
            join Bet b on b.id = v.id.betId
            where b.telegramChatId = :chatId
              and b.won is not null
            order by v.votedAt
            """)
    List<SettledVote> findSettled(@Param("chatId") Long chatId);
}

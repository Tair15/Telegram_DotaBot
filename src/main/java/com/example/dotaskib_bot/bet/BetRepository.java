package com.example.dotaskib_bot.bet;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BetRepository extends JpaRepository<Bet, Long> {
    List<Bet> findByWonIsNull();
    Optional<Bet> findFirstByTelegramChatIdAndPlayerIdAndWonIsNull(Long telegramChatId, Long playerId);
}

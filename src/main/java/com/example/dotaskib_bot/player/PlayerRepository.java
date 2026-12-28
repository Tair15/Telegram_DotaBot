package com.example.dotaskib_bot.player;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PlayerRepository extends JpaRepository<Player, Long> {
    Optional<Player> findBySteamAccountId(Long steamAccountId);
    Optional<Player> findByTelegramUserId(Long telegramUserId);
}

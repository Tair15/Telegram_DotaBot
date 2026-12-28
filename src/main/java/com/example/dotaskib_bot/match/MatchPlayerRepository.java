package com.example.dotaskib_bot.match;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MatchPlayerRepository extends JpaRepository<MatchPlayer, MatchPlayerId> {
}

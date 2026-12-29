package com.example.dotaskib_bot.match;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface MatchRepository extends JpaRepository<Match, Long> {

    @Query("""
            select m from Match m
            join MatchPlayer mp on mp.id.matchId = m.id
            where mp.id.playerId = :playerId
              and m.startTime > :after
            order by m.startTime
            """)
    List<Match> findByPlayerAfter(@Param("playerId") Long playerId,
                                  @Param("after") OffsetDateTime after,
                                  Limit limit);
}

package com.example.dotaskib_bot.match;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;

public interface MatchPlayerRepository extends JpaRepository<MatchPlayer, MatchPlayerId> {

    @Query("""
            select mp from MatchPlayer mp
            join Match m on m.id = mp.id.matchId
            where mp.id.playerId = :playerId
              and m.startTime >= :since
            """)
    List<MatchPlayer> findByPlayerSince(@Param("playerId") Long playerId,
                                        @Param("since") OffsetDateTime since);

    @Query("""
            select mp from MatchPlayer mp
            join Match m on m.id = mp.id.matchId
            where mp.id.playerId = :playerId
              and m.startTime >= :since
              and m.startTime < :until
            """)
    List<MatchPlayer> findByPlayerBetween(@Param("playerId") Long playerId,
                                          @Param("since") OffsetDateTime since,
                                          @Param("until") OffsetDateTime until);

    @Query("""
            select new com.example.dotaskib_bot.match.MatchOutcome(mp.playerSlot, m.radiantWin)
            from MatchPlayer mp
            join Match m on m.id = mp.id.matchId
            where mp.id.playerId = :playerId
              and m.startTime <= :until
            order by m.startTime desc
            """)
    List<MatchOutcome> findLatestOutcomes(@Param("playerId") Long playerId,
                                          @Param("until") OffsetDateTime until,
                                          Limit limit);

    List<MatchPlayer> findByIdMatchIdIn(Collection<Long> matchIds);
}
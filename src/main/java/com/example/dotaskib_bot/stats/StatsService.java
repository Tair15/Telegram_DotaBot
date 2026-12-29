package com.example.dotaskib_bot.stats;

import com.example.dotaskib_bot.match.*;
import com.example.dotaskib_bot.player.Player;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatsService {

    private static final int MAX_STREAK = 100;

    private final MatchPlayerRepository matchPlayerRepository;
    private final MatchRepository matchRepository;

    @Transactional(readOnly = true)
    public PlayerStats playerStats(Player player, StatsPeriod period) {
        return playerStats(player, period.since(), OffsetDateTime.now());
    }

    @Transactional(readOnly = true)
    public PlayerStats playerStats(Player player, OffsetDateTime from, OffsetDateTime to) {
        List<MatchPlayer> mps = matchPlayerRepository.findByPlayerBetween(player.getId(), from, to);
        Map<Long, Match> matches = loadMatches(mps);

        int wins = (int) mps.stream()
                .filter(mp -> MatchResults.isWin(mp, matches.get(mp.getId().getMatchId())))
                .count();

        double avgKills = mps.stream().mapToInt(MatchPlayer::getKills).average().orElse(0);
        double avgDeaths = mps.stream().mapToInt(MatchPlayer::getDeaths).average().orElse(0);
        double avgAssists = mps.stream().mapToInt(MatchPlayer::getAssists).average().orElse(0);

        Optional<Map.Entry<Integer, Long>> topHero = mps.stream()
                .collect(Collectors.groupingBy(MatchPlayer::getHeroId, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue());

        return new PlayerStats(
                player.getNickname(),
                mps.size(),
                wins,
                avgKills,
                avgDeaths,
                avgAssists,
                topHero.map(Map.Entry::getKey).orElse(null),
                topHero.map(Map.Entry::getValue).orElse(0L),
                streak(player.getId(), to),
                bestWinStreak(mps, matches)
        );
    }

    private int bestWinStreak(List<MatchPlayer> mps, Map<Long, Match> matches) {
        List<MatchPlayer> ordered = mps.stream()
                .sorted(Comparator.comparing(mp -> matches.get(mp.getId().getMatchId()).getStartTime()))
                .toList();
        int best = 0;
        int current = 0;
        for (MatchPlayer mp : ordered) {
            current = MatchResults.isWin(mp, matches.get(mp.getId().getMatchId())) ? current + 1 : 0;
            best = Math.max(best, current);
        }
        return best;
    }

    /** Серия на указанный момент: положительная — победы, отрицательная — поражения. */
    @Transactional(readOnly = true)
    public int streak(Long playerId, OffsetDateTime until) {
        List<MatchOutcome> outcomes =
                matchPlayerRepository.findLatestOutcomes(playerId, until, Limit.of(MAX_STREAK));
        if (outcomes.isEmpty()) {
            return 0;
        }
        boolean won = outcomes.get(0).won();
        int length = (int) outcomes.stream().takeWhile(o -> o.won() == won).count();
        return won ? length : -length;
    }

    @Transactional(readOnly = true)
    public PartyStats partyStats(List<Player> players, StatsPeriod period) {
        List<String> nicknames = players.stream().map(Player::getNickname).toList();
        Set<Long> partyIds = players.stream().map(Player::getId).collect(Collectors.toSet());

        List<Long> candidateMatchIds = matchPlayerRepository
                .findByPlayerSince(players.get(0).getId(), period.since()).stream()
                .map(mp -> mp.getId().getMatchId())
                .toList();

        if (candidateMatchIds.isEmpty()) {
            return new PartyStats(nicknames, 0, 0, 0);
        }

        Map<Long, List<MatchPlayer>> byMatch = matchPlayerRepository.findByIdMatchIdIn(candidateMatchIds).stream()
                .filter(mp -> partyIds.contains(mp.getId().getPlayerId()))
                .collect(Collectors.groupingBy(mp -> mp.getId().getMatchId()));

        Map<Long, Match> matches = matchRepository.findAllById(byMatch.keySet()).stream()
                .collect(Collectors.toMap(Match::getId, Function.identity()));

        int games = 0;
        int wins = 0;
        int versus = 0;

        for (Map.Entry<Long, List<MatchPlayer>> entry : byMatch.entrySet()) {
            List<MatchPlayer> inMatch = entry.getValue();

            if (inMatch.size() != partyIds.size()) {
                continue;
            }

            Match match = matches.get(entry.getKey());
            if (match == null) {
                continue;
            }

            long sides = inMatch.stream().map(MatchResults::isRadiant).distinct().count();
            if (sides > 1) {
                versus++;
                continue;
            }

            games++;
            if (MatchResults.isWin(inMatch.get(0), match)) {
                wins++;
            }
        }

        return new PartyStats(nicknames, games, wins, versus);
    }

    private Map<Long, Match> loadMatches(List<MatchPlayer> mps) {
        Set<Long> ids = mps.stream().map(mp -> mp.getId().getMatchId()).collect(Collectors.toSet());
        return matchRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Match::getId, Function.identity()));
    }
}
package com.example.dotaskib_bot.match;

import com.example.dotaskib_bot.opendota.OpenDotaClient;
import com.example.dotaskib_bot.opendota.OpenDotaRecentMatch;
import com.example.dotaskib_bot.player.Player;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class MatchService {

    // 0 — обычный матч, 7 — рейтинг. Ивенты и прочие режимы пропускаем
    private static final Set<Integer> ALLOWED_LOBBY_TYPES = Set.of(0, 7);

    // с запасом, чтобы покрыть любой календарный месяц
    private static final int HISTORY_DAYS = 32;

    private final OpenDotaClient openDotaClient;
    private final MatchRepository matchRepository;
    private final MatchPlayerRepository matchPlayerRepository;

    @Transactional
    public List<MatchPlayer> syncMatches(Player player) {
        return save(player, openDotaClient.findRecentMatches(player.getSteamAccountId()));
    }

    /** Догружает последний месяц целиком. */
    @Transactional
    public List<MatchPlayer> syncHistory(Player player) {
        return save(player, openDotaClient.findMatches(player.getSteamAccountId(), HISTORY_DAYS));
    }

    private List<MatchPlayer> save(Player player, List<OpenDotaRecentMatch> matches) {
        List<MatchPlayer> newMatchPlayers = new ArrayList<>();

        for (OpenDotaRecentMatch m : matches) {
            if (!ALLOWED_LOBBY_TYPES.contains(m.lobbyType())) {
                continue;
            }

            if (!matchRepository.existsById(m.matchId())) {
                matchRepository.save(toMatch(m));
            }

            MatchPlayerId id = new MatchPlayerId(m.matchId(), player.getId());
            if (matchPlayerRepository.existsById(id)) {
                continue;
            }

            MatchPlayer saved = matchPlayerRepository.save(toMatchPlayer(m, id));
            newMatchPlayers.add(saved);
        }

        return newMatchPlayers;
    }

    private Match toMatch(OpenDotaRecentMatch m) {
        Match match = new Match();
        match.setId(m.matchId());
        match.setStartTime(OffsetDateTime.ofInstant(Instant.ofEpochSecond(m.startTime()), ZoneOffset.UTC));
        match.setDuration(m.duration());
        match.setRadiantWin(m.radiantWin());
        match.setGameMode(m.gameMode());
        match.setLobbyType(m.lobbyType());
        return match;
    }

    private MatchPlayer toMatchPlayer(OpenDotaRecentMatch m, MatchPlayerId id) {
        MatchPlayer mp = new MatchPlayer();
        mp.setId(id);
        mp.setHeroId(m.heroId());
        mp.setPlayerSlot(m.playerSlot());
        mp.setKills(m.kills());
        mp.setDeaths(m.deaths());
        mp.setAssists(m.assists());
        mp.setGpm(orZero(m.gpm()));
        mp.setXpm(orZero(m.xpm()));
        mp.setLane(m.lane());
        mp.setTowerDamage(orZero(m.towerDamage()));
        mp.setHeroDamage(orZero(m.heroDamage()));
        mp.setPartySize(m.partySize());
        mp.setLastHits(orZero(m.lastHits()));
        return mp;
    }

    // OpenDota знает эти поля не для всех матчей
    private static int orZero(Integer value) {
        return value == null ? 0 : value;
    }
}
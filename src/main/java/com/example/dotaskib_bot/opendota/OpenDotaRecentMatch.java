package com.example.dotaskib_bot.opendota;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OpenDotaRecentMatch(
        @JsonProperty("match_id") Long matchId,
        @JsonProperty("player_slot") Integer playerSlot,
        @JsonProperty("radiant_win") Boolean radiantWin,
        @JsonProperty("hero_id") Integer heroId,
        @JsonProperty("start_time") Long startTime,
        @JsonProperty("duration") Integer duration,
        @JsonProperty("game_mode") Integer gameMode,
        @JsonProperty("lobby_type") Integer lobbyType,
        @JsonProperty("kills") Integer kills,
        @JsonProperty("deaths") Integer deaths,
        @JsonProperty("assists") Integer assists,
        @JsonProperty("gold_per_min") Integer gpm,
        @JsonProperty("xp_per_min") Integer xpm,
        @JsonProperty("hero_damage") Integer heroDamage,
        @JsonProperty("tower_damage") Integer towerDamage,
        @JsonProperty("last_hits") Integer lastHits,
        @JsonProperty("lane") Integer lane,
        @JsonProperty("party_size") Integer partySize
) {}
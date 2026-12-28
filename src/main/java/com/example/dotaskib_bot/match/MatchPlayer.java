package com.example.dotaskib_bot.match;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "match_players")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MatchPlayer {
    @EmbeddedId
    private MatchPlayerId id;
    private int heroId;
    private int playerSlot;
    private int kills;
    private int deaths;
    private int assists;
    private int gpm;
    private int xpm;
    private Integer lane;
    private int towerDamage;
    private int heroDamage;
    private Integer partySize;
    private int lastHits;
}

package com.example.dotaskib_bot.match;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "matches")
@Getter
@Setter
public class Match {
    @Id
    private long id;
    private OffsetDateTime startTime;
    private int duration;
    private boolean radiantWin;
    private int gameMode;
    private int lobbyType;

    public Match() {
    }
}

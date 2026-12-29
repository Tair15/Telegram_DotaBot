package com.example.dotaskib_bot.bet;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "bet_votes")
@Getter
@Setter
@NoArgsConstructor
public class BetVote {
    @EmbeddedId
    private BetVoteId id;
    private String name;
    private boolean predictedWin;
    private OffsetDateTime votedAt;
}

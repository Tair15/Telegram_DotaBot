package com.example.dotaskib_bot.match;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@EqualsAndHashCode
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MatchPlayerId implements Serializable {
    private Long matchId;
    private Long playerId;
}

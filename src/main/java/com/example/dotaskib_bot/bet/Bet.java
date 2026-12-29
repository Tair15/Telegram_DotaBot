package com.example.dotaskib_bot.bet;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "bets")
@Getter
@Setter
@NoArgsConstructor
public class Bet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long telegramChatId;
    private Long playerId;
    private OffsetDateTime createdAt;
    /** null, пока игра не сыграна */
    private Boolean won;
}

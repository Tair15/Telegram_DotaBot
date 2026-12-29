package com.example.dotaskib_bot.player;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "players")
@Getter
@Setter
public class Player {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long telegramUserId;
    private Long steamAccountId;
    private String nickname;
    private String telegramUsername;
    @CreationTimestamp
    private OffsetDateTime createdAt;

    public Player(){
    }
}


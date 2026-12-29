package com.example.dotaskib_bot.party;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Getter
public class PartyVoteId implements Serializable {
    private Long telegramChatId;
    private Integer messageId;
    private Long telegramUserId;
}

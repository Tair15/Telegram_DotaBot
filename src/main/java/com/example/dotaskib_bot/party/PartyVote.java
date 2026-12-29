package com.example.dotaskib_bot.party;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "party_votes")
@Getter
@Setter
@NoArgsConstructor
public class PartyVote {
    @EmbeddedId
    private PartyVoteId id;
    private String name;
    @Enumerated(EnumType.STRING)
    private PartyChoice choice;
    private OffsetDateTime votedAt;
}

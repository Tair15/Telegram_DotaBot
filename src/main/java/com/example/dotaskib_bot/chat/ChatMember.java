package com.example.dotaskib_bot.chat;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "chat_members")
@Getter
@Setter
public class ChatMember {
    @EmbeddedId
    private ChatMemberId id;
    private boolean muted;
    @CreationTimestamp
    private OffsetDateTime joinedAt;
}

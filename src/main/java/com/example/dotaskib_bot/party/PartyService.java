package com.example.dotaskib_bot.party;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PartyService {

    private final PartyVoteRepository partyVoteRepository;

    /** @return false, если человек уже выбрал этот же вариант */
    @Transactional
    public boolean vote(long chatId, int messageId, long userId, String name, PartyChoice choice) {
        PartyVoteId id = new PartyVoteId(chatId, messageId, userId);
        PartyVote vote = partyVoteRepository.findById(id).orElseGet(PartyVote::new);
        if (vote.getChoice() == choice) {
            return false;
        }
        vote.setId(id);
        vote.setName(name);
        vote.setChoice(choice);
        vote.setVotedAt(OffsetDateTime.now());
        partyVoteRepository.save(vote);
        return true;
    }

    public List<PartyVote> votes(long chatId, int messageId) {
        return partyVoteRepository.findByIdTelegramChatIdAndIdMessageIdOrderByVotedAt(chatId, messageId);
    }
}

package com.example.dotaskib_bot.bet;

import com.example.dotaskib_bot.match.Match;
import com.example.dotaskib_bot.match.MatchPlayer;
import com.example.dotaskib_bot.match.MatchPlayerId;
import com.example.dotaskib_bot.match.MatchPlayerRepository;
import com.example.dotaskib_bot.match.MatchRepository;
import com.example.dotaskib_bot.match.MatchResults;
import com.example.dotaskib_bot.player.Player;
import com.example.dotaskib_bot.player.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BetService {

    public enum VoteResult { ACCEPTED, ALREADY_VOTED, OWN_GAME, CLOSED }

    private final BetRepository betRepository;
    private final BetVoteRepository betVoteRepository;
    private final MatchRepository matchRepository;
    private final MatchPlayerRepository matchPlayerRepository;
    private final PlayerRepository playerRepository;

    /** @return пусто, если на игрока в этом чате уже принимаются ставки */
    @Transactional
    public Optional<Bet> open(long chatId, Player player) {
        if (betRepository.findFirstByTelegramChatIdAndPlayerIdAndWonIsNull(chatId, player.getId()).isPresent()) {
            return Optional.empty();
        }
        Bet bet = new Bet();
        bet.setTelegramChatId(chatId);
        bet.setPlayerId(player.getId());
        bet.setCreatedAt(OffsetDateTime.now());
        return Optional.of(betRepository.save(bet));
    }

    @Transactional
    public VoteResult vote(long betId, long chatId, long userId, String name, boolean predictedWin) {
        Bet bet = betRepository.findById(betId).orElse(null);
        if (bet == null || bet.getTelegramChatId() != chatId || bet.getWon() != null) {
            return VoteResult.CLOSED;
        }
        boolean ownGame = playerRepository.findById(bet.getPlayerId())
                .filter(player -> player.getTelegramUserId() == userId)
                .isPresent();
        if (ownGame) {
            return VoteResult.OWN_GAME; // иначе можно поставить на поражение и слить
        }
        BetVoteId id = new BetVoteId(betId, userId);
        if (betVoteRepository.existsById(id)) {
            return VoteResult.ALREADY_VOTED;
        }
        BetVote vote = new BetVote();
        vote.setId(id);
        vote.setName(name);
        vote.setPredictedWin(predictedWin);
        vote.setVotedAt(OffsetDateTime.now());
        betVoteRepository.save(vote);
        return VoteResult.ACCEPTED;
    }

    public Optional<Player> player(long betId) {
        return betRepository.findById(betId).flatMap(bet -> playerRepository.findById(bet.getPlayerId()));
    }

    public List<BetVote> votes(long betId) {
        return betVoteRepository.findByIdBetIdOrderByVotedAt(betId);
    }

    /** Закрывает ставки, по которым игра уже сыграна. */
    @Transactional
    public List<BetAnnouncement> settle() {
        List<BetAnnouncement> announcements = new ArrayList<>();
        for (Bet bet : betRepository.findByWonIsNull()) {
            List<Match> next = matchRepository.findByPlayerAfter(bet.getPlayerId(), bet.getCreatedAt(), Limit.of(1));
            if (!next.isEmpty()) {
                settle(bet, next.get(0)).ifPresent(announcements::add);
            }
        }
        return announcements;
    }

    private Optional<BetAnnouncement> settle(Bet bet, Match match) {
        MatchPlayer mp = matchPlayerRepository
                .findById(new MatchPlayerId(match.getId(), bet.getPlayerId())).orElseThrow();
        boolean won = MatchResults.isWin(mp, match);
        bet.setWon(won);

        // ставки, сделанные после начала игры, не считаются
        Map<Boolean, List<BetVote>> byInTime = betVoteRepository.findByIdBetIdOrderByVotedAt(bet.getId()).stream()
                .collect(Collectors.partitioningBy(v -> v.getVotedAt().isBefore(match.getStartTime())));
        betVoteRepository.deleteAll(byInTime.get(false));

        List<BetVote> votes = byInTime.get(true);
        if (votes.isEmpty()) {
            return Optional.empty();
        }
        String nickname = playerRepository.findById(bet.getPlayerId()).map(Player::getNickname).orElse("Кто-то");
        return Optional.of(new BetAnnouncement(bet.getTelegramChatId(), """
                🎲 Ставки сыграли: %s — %s
                Угадали: %s
                Мимо: %s""".formatted(nickname, won ? "победа" : "поражение",
                names(votes, won), names(votes, !won))));
    }

    private String names(List<BetVote> votes, boolean predictedWin) {
        String names = votes.stream()
                .filter(v -> v.isPredictedWin() == predictedWin)
                .map(BetVote::getName)
                .collect(Collectors.joining(", "));
        return names.isEmpty() ? "никто" : names;
    }

    public List<BetScore> leaderboard(long chatId) {
        return betVoteRepository.findSettled(chatId).stream()
                .collect(Collectors.groupingBy(SettledVote::telegramUserId))
                .values().stream()
                .map(votes -> new BetScore(
                        votes.get(votes.size() - 1).name(),
                        (int) votes.stream().filter(SettledVote::correct).count(),
                        votes.size()))
                .sorted(Comparator.comparingInt(BetScore::points).reversed()
                        .thenComparingInt(BetScore::total))
                .toList();
    }
}

package com.example.dotaskib_bot.bot;

import com.example.dotaskib_bot.match.MatchService;
import com.example.dotaskib_bot.opendota.OpenDotaClient;
import com.example.dotaskib_bot.opendota.OpenDotaRecentMatch;
import com.example.dotaskib_bot.player.PlayerRepository;
import com.example.dotaskib_bot.player.PlayerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommandHandler {
    private final PlayerService playerService;
    private final PlayerRepository playerRepository;
    private final MatchService matchService;
    private final OpenDotaClient openDotaClient;

    public String handle(IncomingMessage message) {
        String[] parts = message.text().trim().split("\\s+", 2);
        String command = parts[0].split("@")[0];
        String args = parts.length > 1 ? parts[1] : "";

        return switch (command) {
            case "/start" -> "Salam";
            case "/link" -> handleLink(message, args);
            case "/matches" -> handleMatches();
            default -> "Ne ponyal";
        };
    }

    private String handleLink(IncomingMessage message, String args) {
        long accountId;
        try {
            accountId = Long.parseLong(args);
        } catch (NumberFormatException e) {
            return "нужно написать числовой айди, пример </link 282904322>";
        }

        return playerService.link(message, accountId);
    }

    private String handleMatches() {
        return playerRepository.findBySteamAccountId(282904322L)
                .map(p -> "Новых матчей: " + matchService.syncMatches(p).size())
                .orElse("Сначала сделай /link");
    }
}
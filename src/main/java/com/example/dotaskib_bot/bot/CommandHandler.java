package com.example.dotaskib_bot.bot;

import com.example.dotaskib_bot.opendota.OpenDotaClient;
import com.example.dotaskib_bot.opendota.OpenDotaProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CommandHandler {
    private final OpenDotaClient openDotaClient;

    public String handle(IncomingMessage message) {
        String[] parts = message.text().trim().split("\\s+", 2);
        String command = parts[0];
        String args = parts.length > 1 ? parts[1] : "";

        return switch (command) {
            case "/start" -> "Salam";
            case "/link" -> handleLink(message, args);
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

        return openDotaClient.findPlayer(accountId)
                .map(profile -> "Прикрепил акк " + profile.username())
                .orElse("Не нашёл такого игрока, проверь ID");
    }
}

package com.example.dotaskib_bot.player;

/**
 * @param newPlayer только что созданный игрок или null, если нового игрока не появилось
 */
public record LinkResult(String message, Player newPlayer) {

    static LinkResult of(String message) {
        return new LinkResult(message, null);
    }
}

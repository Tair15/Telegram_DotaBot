package com.example.dotaskib_bot.bot;

public record IncomingMessage(long chatId, String chatTitle, long userId, String username, String text) {

    // у групп и супергрупп id отрицательный
    public boolean isGroup() {
        return chatId < 0;
    }
}

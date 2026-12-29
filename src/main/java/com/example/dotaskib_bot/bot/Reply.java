package com.example.dotaskib_bot.bot;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

/**
 * @param html     true, если текст размечен HTML; пользовательские данные в нём должны быть экранированы
 * @param keyboard кнопки под сообщением или null
 */
public record Reply(String text, boolean html, InlineKeyboardMarkup keyboard) {

    static Reply plain(String text) {
        return new Reply(text, false, null);
    }

    static Reply html(String text) {
        return new Reply(text, true, null);
    }

    Reply withKeyboard(InlineKeyboardMarkup keyboard) {
        return new Reply(text, html, keyboard);
    }
}

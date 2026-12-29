package com.example.dotaskib_bot.bot;

/**
 * @param toast        всплывающий текст для нажавшего
 * @param edited       новый вид сообщения с кнопками или null
 * @param announcement отдельное сообщение в чат или null
 */
public record CallbackResult(String toast, Reply edited, Reply announcement) {

    static CallbackResult toast(String text) {
        return new CallbackResult(text, null, null);
    }
}

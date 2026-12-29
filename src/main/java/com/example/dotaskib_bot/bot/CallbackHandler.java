package com.example.dotaskib_bot.bot;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CallbackHandler {

    private final PartyMessages partyMessages;
    private final BetMessages betMessages;

    public CallbackResult handle(long chatId, int messageId, long userId, String name, String data) {
        if (data.startsWith(PartyMessages.PREFIX)) {
            return partyMessages.vote(chatId, messageId, userId, name, data.substring(PartyMessages.PREFIX.length()));
        }
        if (data.startsWith(BetMessages.PREFIX)) {
            return betMessages.vote(chatId, userId, name, data.substring(BetMessages.PREFIX.length()));
        }
        return CallbackResult.toast("Эта кнопка больше не работает");
    }
}

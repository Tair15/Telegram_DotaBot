package com.example.dotaskib_bot.bot;

import com.example.dotaskib_bot.config.BotProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Component
@Slf4j
public class DotaSkibBot implements SpringLongPollingBot, LongPollingSingleThreadUpdateConsumer {
    private final TelegramClient telegramClient;
    private final CommandHandler commandHandler;
    private final BotProperties botProperties;

    public DotaSkibBot(TelegramClient telegramClient, CommandHandler commandHandler, BotProperties botProperties) {
        this.telegramClient = telegramClient;
        this.commandHandler = commandHandler;
        this.botProperties = botProperties;
    }

    @Override
    public String getBotToken() {
        return botProperties.token();
    }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() {
        return this;
    }

    @Override
    public void consume(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }

        Message msg = update.getMessage();
        long chatId = msg.getChatId();

        IncomingMessage incomingMessage = new IncomingMessage(
                chatId,
                msg.getChat().getTitle(),
                msg.getFrom().getId(),
                msg.getText()
        );

        String response;
        try {
            response = commandHandler.handle(incomingMessage);
        }catch (Exception e){
            log.error("Ошибка при обработке сообщения в чате {}", chatId, e);
            response = "Что-то пошло не так, попробуй позже";
        }
        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text(response)
                .build();

        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            log.error("Ne smog otpravit' brat sory {}", chatId, e);
        }
    }
}

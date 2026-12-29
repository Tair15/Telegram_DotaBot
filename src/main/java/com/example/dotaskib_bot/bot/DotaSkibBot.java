package com.example.dotaskib_bot.bot;

import com.example.dotaskib_bot.config.BotProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.Optional;

@Component
@Slf4j
public class DotaSkibBot implements SpringLongPollingBot, LongPollingSingleThreadUpdateConsumer {
    private final TelegramClient telegramClient;
    private final CommandHandler commandHandler;
    private final CallbackHandler callbackHandler;
    private final BotProperties botProperties;

    public DotaSkibBot(TelegramClient telegramClient, CommandHandler commandHandler,
                       CallbackHandler callbackHandler, BotProperties botProperties) {
        this.telegramClient = telegramClient;
        this.commandHandler = commandHandler;
        this.callbackHandler = callbackHandler;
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
        if (update.hasCallbackQuery()) {
            consumeCallback(update.getCallbackQuery());
            return;
        }
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }

        Message msg = update.getMessage();
        long chatId = msg.getChatId();

        IncomingMessage incomingMessage = new IncomingMessage(
                chatId,
                msg.getChat().getTitle(),
                msg.getFrom().getId(),
                msg.getFrom().getUserName(),   // ← новое, может быть null
                msg.getText()
        );

        Reply response;
        try {
            Optional<Reply> reply = commandHandler.handle(incomingMessage);
            if (reply.isEmpty()) {
                return;
            }
            response = reply.get();
        }catch (Exception e){
            log.error("Ошибка при обработке сообщения в чате {}", chatId, e);
            response = Reply.plain("Что-то пошло не так, попробуй позже");
        }
        send(chatId, response);
    }

    private void consumeCallback(CallbackQuery query) {
        if (query.getMessage() == null || query.getData() == null) {
            return;
        }
        long chatId = query.getMessage().getChatId();
        int messageId = query.getMessage().getMessageId();

        CallbackResult result;
        try {
            result = callbackHandler.handle(chatId, messageId,
                    query.getFrom().getId(), query.getFrom().getFirstName(), query.getData());
        } catch (Exception e) {
            log.error("Ошибка при обработке кнопки в чате {}", chatId, e);
            result = CallbackResult.toast("Что-то пошло не так, попробуй позже");
        }

        try {
            telegramClient.execute(AnswerCallbackQuery.builder()
                    .callbackQueryId(query.getId())
                    .text(result.toast())
                    .build());
        } catch (TelegramApiException e) {
            log.warn("Не удалось ответить на нажатие кнопки в чате {}", chatId, e); // например, нажатие устарело
        }

        if (result.edited() != null) {
            try {
                telegramClient.execute(EditMessageText.builder()
                        .chatId(chatId)
                        .messageId(messageId)
                        .text(result.edited().text())
                        .parseMode(result.edited().html() ? "HTML" : null)
                        .replyMarkup(result.edited().keyboard())
                        .build());
            } catch (TelegramApiException e) {
                log.error("Не удалось обновить сообщение в чате {}", chatId, e);
            }
        }
        if (result.announcement() != null) {
            send(chatId, result.announcement());
        }
    }

    private void send(long chatId, Reply response) {
        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text(response.text())
                .parseMode(response.html() ? "HTML" : null)
                .replyMarkup(response.keyboard())
                .build();

        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            log.error("Ne smog otpravit' brat sory {}", chatId, e);
        }
    }
}

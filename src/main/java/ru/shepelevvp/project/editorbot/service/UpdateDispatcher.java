package ru.shepelevvp.project.editorbot.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import ru.shepelevvp.project.editorbot.service.handler.CallbackQueryHandler;
import ru.shepelevvp.project.editorbot.service.handler.CommandHandler;
import ru.shepelevvp.project.editorbot.service.handler.MessageHandler;
import ru.shepelevvp.project.editorbot.telegram.Bot;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
@Slf4j
public class UpdateDispatcher {

    final MessageHandler messageHandler;
    final CommandHandler commandHandler;
    final CallbackQueryHandler callbackQueryHandler;
    final CallbackDispatcher callbackDispatcher;
    final CommandDispatcher commandDispatcher;
    final MessageDispatcher messageDispatcher;

    public BotApiMethod<?> dispatch(Update update, Bot bot) {
        if (update.hasCallbackQuery()) {
            return callbackDispatcher.dispatch(update.getCallbackQuery(), bot);
//            return callbackQueryHandler.answer(update.getCallbackQuery(), bot);
        }
        if (update.hasMessage()) {
            Message message = update.getMessage();
            if (message.hasText()) {
                if (message.getText().charAt(0) == '/') {
                    return commandDispatcher.dispatch(message, bot);
//                    return commandHandler.answer(message, bot);
                }
            }
            return messageDispatcher.dispatch(message, bot);
//            return messageHandler.answer(message, bot);
        }
        log.info("Unsupported update {}", update);
        return null;
    }
}

package ru.shepelevvp.project.editorbot.service.strategy;

import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import ru.shepelevvp.project.editorbot.telegram.Bot;

public interface CallbackHandler {
    boolean canHandle(String callbackData);
    BotApiMethod<?> handle(CallbackQuery callbackQuery, Bot bot);
}

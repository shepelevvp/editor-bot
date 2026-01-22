package ru.shepelevvp.project.editorbot.service.strategy;

import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;
import ru.shepelevvp.project.editorbot.telegram.Bot;

public interface CommandHandler {
    boolean canHandle(String Message);
    BotApiMethod<?> handle(Message message, Bot bot);
}



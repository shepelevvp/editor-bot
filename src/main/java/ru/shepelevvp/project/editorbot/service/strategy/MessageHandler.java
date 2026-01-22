package ru.shepelevvp.project.editorbot.service.strategy;


import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;
import ru.shepelevvp.project.editorbot.entity.user.Action;
import ru.shepelevvp.project.editorbot.entity.user.User;
import ru.shepelevvp.project.editorbot.telegram.Bot;

public interface MessageHandler {
    boolean canHandle(Action action);
    BotApiMethod<?> handle(Message message, Bot bot);
}

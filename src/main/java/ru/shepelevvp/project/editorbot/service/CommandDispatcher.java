package ru.shepelevvp.project.editorbot.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;
import ru.shepelevvp.project.editorbot.service.strategy.CommandHandler;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import java.util.List;

@Slf4j
@Component
public class CommandDispatcher {
    private final List<CommandHandler> commandHandlers;

    public CommandDispatcher(List<CommandHandler> commandHandlers) {
        this.commandHandlers = commandHandlers;
    }

    public BotApiMethod<?> dispatch(Message message, Bot bot) {
        String command = message.getText();

        for (CommandHandler commandHandler : commandHandlers) {
            if (commandHandler.canHandle(command)) {
                return commandHandler.handle(message, bot);
            }
        }

        log.debug("Не найден обработчик для command: {}", command);
        return null;
    }
}

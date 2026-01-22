package ru.shepelevvp.project.editorbot.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import ru.shepelevvp.project.editorbot.service.strategy.CallbackHandler;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import java.util.List;

@Slf4j
@Component
public class CallbackDispatcher {

    private final List<CallbackHandler> callbackHandlers;

    public CallbackDispatcher(List<CallbackHandler> callbackHandlers) {
        this.callbackHandlers = callbackHandlers;
    }

    public BotApiMethod<?> dispatch(CallbackQuery callbackQuery, Bot bot) {
        String callbackData = callbackQuery.getData();

        for (CallbackHandler callbackHandler : callbackHandlers) {
            if (callbackHandler.canHandle(callbackData)) {
                return callbackHandler.handle(callbackQuery, bot);
            }
        }

        log.debug("Не найден обработчик для callback: {}", callbackData);
        return null;
    }
}

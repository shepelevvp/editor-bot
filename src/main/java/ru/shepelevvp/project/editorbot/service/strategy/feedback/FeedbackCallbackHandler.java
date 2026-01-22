package ru.shepelevvp.project.editorbot.service.strategy.feedback;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.strategy.CallbackHandler;
import ru.shepelevvp.project.editorbot.telegram.Bot;

@Component
@RequiredArgsConstructor
public class FeedbackCallbackHandler implements CallbackHandler {

    private final AnswerMethodFactory answerMethodFactory;

    @Override
    public boolean canHandle(String callbackData) {
        return false;
    }

    @Override
    public BotApiMethod<?> handle(CallbackQuery callbackQuery, Bot bot) {
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                """
                        feedback
                        """,
                null
        );
    }
}

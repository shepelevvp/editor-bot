package ru.shepelevvp.project.editorbot.service.strategy.help;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import ru.shepelevvp.project.editorbot.entity.keyboard.Button;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.strategy.CallbackHandler;
import ru.shepelevvp.project.editorbot.telegram.Bot;


@Component
@RequiredArgsConstructor
    public class HelpCallbackHandler implements CallbackHandler {

        private final AnswerMethodFactory answerMethodFactory;

        @Override
        public boolean canHandle(String callbackData) {
            return callbackData.equals(Button.HELP.toString()) || callbackData.equals(Button.HELP_BACK.toString());
        }

        @Override
        public BotApiMethod<?> handle(CallbackQuery callbackQuery, Bot bot) {
            return answerMethodFactory.getEditMessageText(
                    callbackQuery,
                    """
                            здесь должен быть текст для help
                            """,
                    null
            );
        }
    }

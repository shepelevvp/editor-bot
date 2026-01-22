package ru.shepelevvp.project.editorbot.service.strategy.help;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.strategy.CallbackHandler;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import static ru.shepelevvp.project.editorbot.service.data.CallbackData.HELP;

@Component
@RequiredArgsConstructor
    public class HelpCallbackHandler implements CallbackHandler {

        private final AnswerMethodFactory answerMethodFactory;

        @Override
        public boolean canHandle(String callbackData) {
            return callbackData.equals(HELP);
        }

        @Override
        public BotApiMethod<?> handle(CallbackQuery callbackQuery, Bot bot) {
            return answerMethodFactory.getEditMessageText(
                    callbackQuery,
                    """
                            help
                            """,
                    null
            );
        }
    }

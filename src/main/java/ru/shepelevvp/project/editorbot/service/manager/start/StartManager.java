package ru.shepelevvp.project.editorbot.service.manager.start;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.factory.KeyboardFactory;
import ru.shepelevvp.project.editorbot.service.manager.AbstractManager;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import java.util.List;

import static ru.shepelevvp.project.editorbot.service.data.CallbackData.FEEDBACK;
import static ru.shepelevvp.project.editorbot.service.data.CallbackData.HELP;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class StartManager extends AbstractManager {

    final AnswerMethodFactory answerMethodFactory;
    final KeyboardFactory keyboardFactory;

    public SendMessage answerCommand(Message message, Bot bot) {
        return answerMethodFactory.getSendMessage(
                message.getChatId(),
                """
                        Привет!
                        """,
                keyboardFactory.getInlineKeyboard(
                        List.of("Помощь", "Обратная связь"),
                        List.of(2),
                        List.of(HELP, FEEDBACK)
                )
        );
    }

    @Override
    public BotApiMethod<?> answerMassage(Message message, Bot bot) {
        return null;
    }

    @Override
    public BotApiMethod<?> answerCallbackQuery(CallbackQuery callbackQuery, Bot bot) {
        return null;
    }
}

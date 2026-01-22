package ru.shepelevvp.project.editorbot.service.strategy.timetable;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import ru.shepelevvp.project.editorbot.entity.keyboard.KeyboardType;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.keyboard.KeyboardCallbackService;
import ru.shepelevvp.project.editorbot.service.strategy.CallbackHandler;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import static ru.shepelevvp.project.editorbot.service.data.CallbackData.TIMETABLE_ADD;

@Component
@RequiredArgsConstructor
public class TimetableAdd_CallbackHandler implements CallbackHandler {


    private final AnswerMethodFactory answerMethodFactory;
    private final KeyboardCallbackService keyboardService;

    @Override
    public boolean canHandle(String callbackData) {
        return callbackData.equals(TIMETABLE_ADD);
    }

    @Override
    public BotApiMethod<?> handle(CallbackQuery callbackQuery, Bot bot) {
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                """
                        ✏️ Выберете день, в который хотите добавить занятие:
                        """,
                keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_ADD)
        );
    }
}

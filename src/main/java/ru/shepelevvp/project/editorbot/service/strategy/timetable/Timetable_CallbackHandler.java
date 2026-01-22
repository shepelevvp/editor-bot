package ru.shepelevvp.project.editorbot.service.strategy.timetable;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import ru.shepelevvp.project.editorbot.entity.keyboard.KeyboardType;
import ru.shepelevvp.project.editorbot.entity.user.Role;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.keyboard.KeyboardCallbackService;
import ru.shepelevvp.project.editorbot.service.strategy.CallbackHandler;
import ru.shepelevvp.project.editorbot.services.UserService;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import static ru.shepelevvp.project.editorbot.service.data.CallbackData.TIMETABLE;

@Component
@RequiredArgsConstructor
public class Timetable_CallbackHandler implements CallbackHandler {

    private final AnswerMethodFactory answerMethodFactory;
    private final KeyboardCallbackService keyboardService;
    private final UserService userService;

    @Override
    public boolean canHandle(String callbackData) {
        return callbackData.equals(TIMETABLE);
    }

    @Override
    public BotApiMethod<?> handle(CallbackQuery callbackQuery, Bot bot) {
        Role userRole = userService.findRoleByChatId(callbackQuery.getMessage().getChatId());
        if (userRole == Role.STUDENT) {
            return answerMethodFactory.getEditMessageText(
                    callbackQuery,
                    """
                            📆 Здесь вы можете управлять вашим расписание
                            """,
                    keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_MAIN_MENU_STUDENT)
            );
        }
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                """
                        📆 Здесь вы можете управлять вашим расписанием
                        """,
                keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_MAIN_MENU_TEACHER)
        );
    }
}

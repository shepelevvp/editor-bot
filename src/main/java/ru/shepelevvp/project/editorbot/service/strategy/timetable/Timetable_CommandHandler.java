package ru.shepelevvp.project.editorbot.service.strategy.timetable;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;
import ru.shepelevvp.project.editorbot.entity.keyboard.KeyboardType;
import ru.shepelevvp.project.editorbot.entity.user.Role;
import ru.shepelevvp.project.editorbot.service.data.Command;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.keyboard.KeyboardCallbackService;
import ru.shepelevvp.project.editorbot.service.strategy.CommandHandler;
import ru.shepelevvp.project.editorbot.services.UserService;
import ru.shepelevvp.project.editorbot.telegram.Bot;

@Component
@RequiredArgsConstructor
public class Timetable_CommandHandler implements CommandHandler {

    private final AnswerMethodFactory answerMethodFactory;
    private final UserService userService;
    private final KeyboardCallbackService keyboardCallbackService;

    @Override
    public boolean canHandle(String Message) {
        return Message.equals(Command.TIMETABLE);
    }

    @Override
    public BotApiMethod<?> handle(Message message, Bot bot) {
        Role userRole = userService.findRoleByChatId(message.getChatId());
        if (userRole == Role.STUDENT) {
            return answerMethodFactory.getSendMessage(
                    message.getChatId(),
                    """
                            📆 Здесь вы можете управлять вашим расписание
                            """,
                    keyboardCallbackService.getInlineKeyboard(KeyboardType.TIMETABLE_MAIN_MENU_STUDENT)
            );
        }
        return answerMethodFactory.getSendMessage(
                message.getChatId(),
                """
                        📆 Здесь вы можете управлять вашим расписанием
                        """,
                keyboardCallbackService.getInlineKeyboard(KeyboardType.TIMETABLE_MAIN_MENU_TEACHER)
        );
    }
}

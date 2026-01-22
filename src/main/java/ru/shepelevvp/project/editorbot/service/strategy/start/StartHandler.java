package ru.shepelevvp.project.editorbot.service.strategy.start;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;
import ru.shepelevvp.project.editorbot.entity.keyboard.KeyboardType;
import ru.shepelevvp.project.editorbot.service.data.Command;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.keyboard.KeyboardCallbackService;
import ru.shepelevvp.project.editorbot.service.strategy.CommandHandler;
import ru.shepelevvp.project.editorbot.telegram.Bot;

@Component
@RequiredArgsConstructor
public class StartHandler implements CommandHandler {

    private final AnswerMethodFactory answerMethodFactory;
    private final KeyboardCallbackService keyboardCallbackService;


    @Override
    public boolean canHandle(String Message) {
        return Message.equals(Command.START_COMMAND);
    }

    @Override
    public BotApiMethod<?> handle(Message message, Bot bot) {
        return answerMethodFactory.getSendMessage(
                message.getChatId(),
                """
                        Привет!
                        """,
                keyboardCallbackService.getInlineKeyboard(KeyboardType.COMMAND_START)
        );
    }
}

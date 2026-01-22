package ru.shepelevvp.project.editorbot.service.strategy.feedback;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;
import ru.shepelevvp.project.editorbot.service.data.Command;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.strategy.CommandHandler;
import ru.shepelevvp.project.editorbot.telegram.Bot;

@Component
@RequiredArgsConstructor
public class FeedbackCommandHandler implements CommandHandler {

    private final AnswerMethodFactory answerMethodFactory;

    @Override
    public boolean canHandle(String Message) {
        return Message.equals(Command.FEEDBACK_COMMAND);
    }

    @Override
    public BotApiMethod<?> handle(Message message, Bot bot) {
        return answerMethodFactory.getSendMessage(
                message.getChatId(),
                """
                        feedback
                        """,
                null
        );
    }
}

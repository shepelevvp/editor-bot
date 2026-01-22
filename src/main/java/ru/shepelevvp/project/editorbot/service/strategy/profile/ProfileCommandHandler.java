package ru.shepelevvp.project.editorbot.service.strategy.profile;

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
public class ProfileCommandHandler implements CommandHandler {

    private final AnswerMethodFactory answerMethodFactory;
    private final KeyboardCallbackService keyboardCallbackService;
    private final TextForProfile textProfile;

    @Override
    public boolean canHandle(String Message) {
        return Message.equals(Command.PROFILE);
    }

    @Override
    public BotApiMethod<?> handle(Message message, Bot bot) {
        Long chatId = message.getChatId();
        return answerMethodFactory.getSendMessage(
                chatId,
                textProfile.getProfileText(chatId),
                keyboardCallbackService.getInlineKeyboard(KeyboardType.PROFILE_REFRESH_TOKEN)
        );
    }
}

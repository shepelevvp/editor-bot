package ru.shepelevvp.project.editorbot.service.strategy.profile;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import ru.shepelevvp.project.editorbot.entity.keyboard.KeyboardType;
import ru.shepelevvp.project.editorbot.repository.UserRepository;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.keyboard.KeyboardCallbackService;
import ru.shepelevvp.project.editorbot.service.strategy.CallbackHandler;
import ru.shepelevvp.project.editorbot.services.UserService;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import java.util.UUID;

import static ru.shepelevvp.project.editorbot.service.data.CallbackData.PROFILE_REFRESH_TOKEN;

@Component
@RequiredArgsConstructor
public class ProfileCallbackHandler implements CallbackHandler {

    private final AnswerMethodFactory answerMethodFactory;
    private final KeyboardCallbackService keyboardService;
    private final UserService userService;
    private final TextForProfile textProfile;

    @Override
    public boolean canHandle(String callbackData) {
        return callbackData.equals(PROFILE_REFRESH_TOKEN);
    }

    @Override
    // todo Обработать разные варианты при throw
    public BotApiMethod<?> handle(CallbackQuery callbackQuery, Bot bot) {
        Long chatId = callbackQuery.getMessage().getChatId();
        userService.refreshTokenOrThrow(chatId);
//        String newToken = UUID.randomUUID().toString();
//        int refreshToken = userService.refreshToken(chatId, newToken);
//        if (refreshToken == 0) {
//            return answerMethodFactory.getSendMessage(chatId, "Пользователь не найден", null);
//        }

        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                textProfile.getProfileText(chatId),
                keyboardService.getInlineKeyboard(KeyboardType.PROFILE_REFRESH_TOKEN)
        );
    }
}

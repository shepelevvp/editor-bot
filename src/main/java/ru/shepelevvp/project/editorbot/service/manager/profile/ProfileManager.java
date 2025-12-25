package ru.shepelevvp.project.editorbot.service.manager.profile;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import ru.shepelevvp.project.editorbot.repository.UserRepository;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.factory.KeyboardFactory;
import ru.shepelevvp.project.editorbot.service.manager.AbstractManager;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import java.util.List;

import static ru.shepelevvp.project.editorbot.service.data.CallbackData.PROFILE_REFRESH_TOKEN;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public class ProfileManager extends AbstractManager {

    final UserRepository userRepository;
    final AnswerMethodFactory answerMethodFactory;
    final KeyboardFactory keyboardFactory;

    @Override
    public BotApiMethod<?> answerCommand(Message message, Bot bot) {
        return showProfile(message);
    }

    @Override
    public BotApiMethod<?> answerMassage(Message message, Bot bot) {
        return null;
    }

    @Override
    public BotApiMethod<?> answerCallbackQuery(CallbackQuery callbackQuery, Bot bot) {
        switch (callbackQuery.getData()) {
            case PROFILE_REFRESH_TOKEN -> {
                return refreshTeken(callbackQuery);
            }
        }
        return null;
    }

    private BotApiMethod<?> showProfile(Message message) {
        Long chatId = message.getChatId();
        return answerMethodFactory.getSendMessage(
                chatId,
                getProfileText(chatId),
                keyboardFactory.getInlineKeyboard(
                        List.of("Обновить токен"),
                        List.of(1),
                        List.of(PROFILE_REFRESH_TOKEN)
                )
        );
    }

    private BotApiMethod<?> showProfile(CallbackQuery callbackQuery) {
        Long chatId = callbackQuery.getMessage().getChatId();
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                getProfileText(chatId),
                keyboardFactory.getInlineKeyboard(
                        List.of("Обновить токен"),
                        List.of(1),
                        List.of(PROFILE_REFRESH_TOKEN)
                )
        );
    }

    private String getProfileText(Long chatId) {
        StringBuilder text = new StringBuilder("Профиль");
        var user = userRepository.findById(chatId).orElseThrow();
        var details = user.getUserDetails();
        if (details.getUsername() == null) {
            text.append("\nИмя пользователя - ").append(details.getUsername());
        } else {
            text.append("\nИмя пользователя - ").append(details.getFirstName());
        }
        text.append("\nРоль - ").append(user.getRole().name());
        text.append("\nВаш уникальный токен:\n").append(user.getToken());
        text.append("\n\nЭтот токен необходим для того, чтобы ученик" +
                " и преподаватель могли установить связь между собой");
        return text.toString();
    }
    private BotApiMethod<?> refreshTeken(CallbackQuery callbackQuery) {
        var user = userRepository.findUserByChatId(callbackQuery.getMessage().getChatId());
        user.refreshTeken();
        userRepository.save(user);
        return showProfile(callbackQuery);
    }
}

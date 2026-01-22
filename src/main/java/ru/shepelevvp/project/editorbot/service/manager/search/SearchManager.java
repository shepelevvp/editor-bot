package ru.shepelevvp.project.editorbot.service.manager.search;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import ru.shepelevvp.project.editorbot.entity.user.Action;
import ru.shepelevvp.project.editorbot.entity.user.Role;
import ru.shepelevvp.project.editorbot.entity.user.User;
import ru.shepelevvp.project.editorbot.repository.UserRepository;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.factory.KeyboardFactory;
import ru.shepelevvp.project.editorbot.service.manager.AbstractManager;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import java.util.List;

import static ru.shepelevvp.project.editorbot.service.data.CallbackData.SEARCH_CANCEL;

@Slf4j
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class SearchManager extends AbstractManager {

    final AnswerMethodFactory answerMethodFactory;
    final KeyboardFactory keyboardFactory;
    final UserRepository userRepository;

    @Override
    public BotApiMethod<?> answerCommand(Message message, Bot bot) {
        return askToken(message);
    }

    @Override
    public BotApiMethod<?> answerMassage(Message message, Bot bot) {
        try {
            bot.execute(answerMethodFactory.getDeleteMessage(
                    message.getChatId(), message.getMessageId() - 1
            ));
        } catch (TelegramApiException e) {
            log.error(e.getMessage());
        }
        var user = userRepository.findUserByChatId(message.getChatId());
//        switch (user.getAction()) {
//            case SENDING_TOKEN -> {
//                return checkToken(message, user);
//            }
//        }
        return null;
    }

    @Override
    public BotApiMethod<?> answerCallbackQuery(CallbackQuery callbackQuery, Bot bot) {
        switch (callbackQuery.getData()) {
            case SEARCH_CANCEL -> {
                try {
                    return cancel(callbackQuery, bot);
                } catch (TelegramApiException e) {
                    log.error(e.getMessage());
                }
            }
        }
        return null;
    }

    private BotApiMethod<?> checkToken(Message message,
                                       User user) {
        String token = message.getText();
        var userTwo = userRepository.findUserByToken(token);
        if (userTwo == null) {
            return answerMethodFactory.getSendMessage(
                    message.getChatId(),
                    String.format("По токену %s не найдено ни одного пользователя\n\nПовторите попытку", token),
                    keyboardFactory.getInlineKeyboard(
                            List.of("Отмена операции"),
                            List.of(1),
                            List.of(SEARCH_CANCEL)
                    )
            );
        }
        if (validation(user, userTwo)) {
            if (user.getRole() == Role.TEACHER) {
                user.addUser(userTwo);
            } else {
                userTwo.addUser(user);
            }
//            user.setAction(Action.FREE);
            userRepository.save(user);
            userRepository.save(userTwo);
            return answerMethodFactory.getSendMessage(
                    message.getChatId(),
                    "Связь успешно установлена",
                    null
            );
        }
        return answerMethodFactory.getSendMessage(
                message.getChatId(),
                String.format("С токеном %s у вас одинаковая роль (Учитель или ученик)\n\nПовторите попытку", token),
                keyboardFactory.getInlineKeyboard(
                        List.of("Отмена операции"),
                        List.of(1),
                        List.of(SEARCH_CANCEL)
                )
        );

    }

    private BotApiMethod<?> cancel(CallbackQuery callbackQuery, Bot bot) throws TelegramApiException {
        Long chatId = callbackQuery.getMessage().getChatId();
        var user = userRepository.findUserByChatId(chatId);
//        user.setAction(Action.FREE);
        userRepository.save(user);

        bot.execute(answerMethodFactory.getAnswerCallbackQuery(
                callbackQuery.getId(),
                "Операция отменена успешно"
        ));
        return answerMethodFactory.getDeleteMessage(
                chatId, callbackQuery.getMessage().getMessageId()
        );
    }

    private boolean validation (User userOne, User userTwo) {
        return !userOne.getRole().equals(userTwo.getRole());
    }

    private BotApiMethod<?> askToken(Message message) {
        Long chatId = message.getChatId();
        var user = userRepository.findUserByChatId(chatId);
//        user.setAction(Action.SENDING_TOKEN);
        userRepository.save(user);
        return answerMethodFactory.getSendMessage(
                chatId,
                "Отправьте токен",
                keyboardFactory.getInlineKeyboard(
                        List.of("Отмена операции"),
                        List.of(1),
                        List.of(SEARCH_CANCEL)
                )
                );
    }
}

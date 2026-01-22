package ru.shepelevvp.project.editorbot.service.strategy.auth;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import ru.shepelevvp.project.editorbot.entity.redis.RedisKey;
import ru.shepelevvp.project.editorbot.entity.user.Action;
import ru.shepelevvp.project.editorbot.entity.user.Role;
import ru.shepelevvp.project.editorbot.repository.UserRepository;
import ru.shepelevvp.project.editorbot.service.data.CallbackData;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.factory.KeyboardFactory;
import ru.shepelevvp.project.editorbot.service.redis.RedisService;
import ru.shepelevvp.project.editorbot.service.strategy.CallbackHandler;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import static ru.shepelevvp.project.editorbot.service.data.CallbackData.AUTH_STUDENT;
import static ru.shepelevvp.project.editorbot.service.data.CallbackData.AUTH_TEACHER;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthTeacher_CallbackHandler implements CallbackHandler {
    private final UserRepository userRepository;
    private final AnswerMethodFactory answerMethodFactory;
    private final KeyboardFactory keyboardFactory;
    private final RedisService redisService;
    @Override
    public boolean canHandle(String callbackData) {
        return callbackData.equals(CallbackData.AUTH_TEACHER);
    }

    @Override
    public BotApiMethod<?> handle(CallbackQuery callbackQuery, Bot bot) {
        Long chatId = callbackQuery.getMessage().getChatId();
        Integer messageId = callbackQuery.getMessage().getMessageId();
        var user = userRepository.findById(chatId).orElseThrow();
        user.setRole(Role.TEACHER);
        RedisKey keyActionId = RedisKey.builder()
                .chatId(chatId)
                .component(Action.ACTION_REDIS.toString())
                .build();
        redisService.saveData(keyActionId.toString(), Action.FREE);
        userRepository.save(user);

        try {
            bot.execute(answerMethodFactory.getAnswerCallbackQuery(
                    callbackQuery.getId(),
                    """
                            Авторизация прошла успешно, повторите предыдущий запрос
                            """
            ));
        } catch (TelegramApiException e) {
            log.error(e.getMessage());
        }
        return answerMethodFactory.getDeleteMessage(
                chatId,
                messageId
        );
    }
}

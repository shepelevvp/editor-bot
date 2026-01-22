package ru.shepelevvp.project.editorbot.service.strategy.auth;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;
import ru.shepelevvp.project.editorbot.entity.redis.RedisKey;
import ru.shepelevvp.project.editorbot.entity.user.Action;
import ru.shepelevvp.project.editorbot.repository.UserRepository;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.factory.KeyboardFactory;
import ru.shepelevvp.project.editorbot.service.redis.RedisService;
import ru.shepelevvp.project.editorbot.service.strategy.MessageHandler;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import java.util.List;

import static ru.shepelevvp.project.editorbot.service.data.CallbackData.AUTH_STUDENT;
import static ru.shepelevvp.project.editorbot.service.data.CallbackData.AUTH_TEACHER;

@Slf4j
@Component
@RequiredArgsConstructor
public class Auth_MessageHandler implements MessageHandler {
    private final UserRepository userRepository;
    private final AnswerMethodFactory answerMethodFactory;
    private final KeyboardFactory keyboardFactory;
    private final RedisService redisService;

    @Override
    public boolean canHandle(Action action) {
        return action.equals(Action.AUTH);
    }

    @Override
    public BotApiMethod<?> handle(Message message, Bot bot) {
        Long chatId = message.getChatId();
        var user = userRepository.findById(chatId).orElseThrow();
//        user.setAction(Action.AUTH);
        RedisKey keyActionId = RedisKey.builder()
                .chatId(chatId)
                .component(Action.ACTION_REDIS.toString())
                .build();
        redisService.saveData(keyActionId.toString(), Action.AUTH);
        userRepository.save(user);

        return answerMethodFactory.getSendMessage(
                chatId,
                """
                        Выбирите свою роль:
                        """,
                keyboardFactory.getInlineKeyboard(
                        List.of("Ученик", "Учитель"),
                        List.of(2),
                        List.of(AUTH_STUDENT, AUTH_TEACHER)
                )
        );
    }
}

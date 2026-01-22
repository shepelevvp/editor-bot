package ru.shepelevvp.project.editorbot.service;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import ru.shepelevvp.project.editorbot.entity.keyboard.KeyboardType;
import ru.shepelevvp.project.editorbot.entity.redis.RedisKey;
import ru.shepelevvp.project.editorbot.entity.user.Action;
import ru.shepelevvp.project.editorbot.repository.UserRepository;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.keyboard.KeyboardCallbackService;
import ru.shepelevvp.project.editorbot.service.redis.RedisService;
import ru.shepelevvp.project.editorbot.service.strategy.MessageHandler;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageDispatcher {

    private final AnswerMethodFactory answerMethodFactory;
    private final List<MessageHandler> messageHandlers;
    private final UserRepository userRepository;
    private final KeyboardCallbackService keyboardService;
    private final RedisService redisService;

    public BotApiMethod<?> dispatch(Message message, Bot bot) {
        Long cheatId = message.getChatId();
        RedisKey key = RedisKey.builder()
                .chatId(cheatId)
                .component(Action.ACTION_REDIS.toString())
                .build();
        if (redisService.getValue(key.toString(), Action.class) != null) {
            Action action = redisService.getValue(key.toString(), Action.class);
            for (var messageHandler : messageHandlers) {
                if (messageHandler.canHandle(action)) {
                    return messageHandler.handle(message, bot);
                }
            }
        }

        log.debug("Не найден обработчик для сообщения: {}", message.getText());
        return createDefaultResponse(message);
    }

    private BotApiMethod<?> createDefaultResponse(Message message) {
        return answerMethodFactory.getSendMessage(
                message.getChatId(),
                String.format(
                        """
                        Я не понимаю сообщение:
                        %s
                        
                        Используйте команды из меню.""",
                        message.getText()),
                keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_MAIN_MENU_STUDENT)

        );
    }


}

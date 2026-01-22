package ru.shepelevvp.project.editorbot.service.strategy.timetable;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;

import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import ru.shepelevvp.project.editorbot.entity.keyboard.KeyboardType;
import ru.shepelevvp.project.editorbot.entity.redis.RedisKey;
import ru.shepelevvp.project.editorbot.entity.user.Action;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.keyboard.KeyboardCallbackService;
import ru.shepelevvp.project.editorbot.service.redis.RedisService;
import ru.shepelevvp.project.editorbot.service.strategy.MessageHandler;
import ru.shepelevvp.project.editorbot.services.TimetableService;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import java.util.UUID;

import static ru.shepelevvp.project.editorbot.entity.user.Action.SENDING_TITLE;
import static ru.shepelevvp.project.editorbot.service.data.CallbackData.TIMETABLE_ID;

@Slf4j
@Component
@RequiredArgsConstructor
public class TimetableTitle_MessageHandler implements MessageHandler {

    private final AnswerMethodFactory answerMethodFactory;
    private final KeyboardCallbackService keyboardService;
    private final RedisService redisService;
    private final TimetableService timetableService;

    @Override
    public boolean canHandle(Action action) {
        return action.equals(SENDING_TITLE);
    }

    @Override
    public BotApiMethod<?> handle(Message message, Bot bot) {
        try {
            bot.execute(answerMethodFactory.getDeleteMessage(
                    message.getChatId(), message.getMessageId() - 1
            ));
            bot.execute(answerMethodFactory.getSendMessage(
                    message.getChatId(),
                    "Значение успешно установлено",
                    null));
        } catch (TelegramApiException e) {
            log.debug(e.getMessage());
        }
        return setTitle(message);
    }

    private BotApiMethod<?> setTitle(Message message) {
        RedisKey keyTimetableId = RedisKey.builder()
                .chatId(message.getChatId())
                .component(TIMETABLE_ID)
                .build();
        RedisKey keyActionId = RedisKey.builder()
                .chatId(message.getChatId())
                .component(Action.ACTION_REDIS.toString())
                .build();
        redisService.saveData(keyActionId.toString(), Action.FREE);
        String timetableId = redisService.getValue(keyTimetableId.toString(), String.class);
        timetableService.putTitleByTimetableId(UUID.fromString(timetableId), message.getText());
        return answerMethodFactory.getSendMessage(
                message.getChatId(),
                "Вы можете настроить описание и заголовок",
                keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_ADD_USER)
        );
    }
}

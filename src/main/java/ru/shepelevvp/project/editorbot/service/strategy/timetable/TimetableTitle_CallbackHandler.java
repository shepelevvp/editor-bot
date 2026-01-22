package ru.shepelevvp.project.editorbot.service.strategy.timetable;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import ru.shepelevvp.project.editorbot.entity.exception.UserNotFoundException;
import ru.shepelevvp.project.editorbot.entity.keyboard.KeyboardType;
import ru.shepelevvp.project.editorbot.entity.redis.RedisKey;
import ru.shepelevvp.project.editorbot.entity.user.Action;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.keyboard.KeyboardCallbackService;
import ru.shepelevvp.project.editorbot.service.redis.RedisService;
import ru.shepelevvp.project.editorbot.service.strategy.CallbackHandler;
import ru.shepelevvp.project.editorbot.services.DetailsService;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import static ru.shepelevvp.project.editorbot.service.data.CallbackData.*;

@Component
@RequiredArgsConstructor
public class TimetableTitle_CallbackHandler implements CallbackHandler {

    private final AnswerMethodFactory answerMethodFactory;
    public final KeyboardCallbackService keyboardService;
    public final RedisService redisService;
    public final DetailsService detailsService;


    @Override
    public boolean canHandle(String callbackData) {
        return callbackData.equals(TIMETABLE_ADD_TITLE);
    }

    @Override
    public BotApiMethod<?> handle(CallbackQuery callbackQuery, Bot bot) {
        RedisKey keyTimetableId = RedisKey.builder()
                .chatId(callbackQuery.getMessage().getChatId())
                .component(TIMETABLE_ID)
                .build();
        RedisKey keyActionId = RedisKey.builder()
                .chatId(callbackQuery.getMessage().getChatId())
                .component(Action.ACTION_REDIS.toString())
                .build();
        redisService.saveData(keyActionId.toString(), Action.SENDING_TITLE);
        detailsService.addTimetableIdByChatId(
                redisService.getValue(keyTimetableId.toString(), String.class),
                callbackQuery.getMessage().getChatId()
        );
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                "Введите заголовок:",
                keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_ADD_TITLE)
        );
    }
}

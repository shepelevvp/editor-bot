package ru.shepelevvp.project.editorbot.service.strategy.timetable;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import ru.shepelevvp.project.editorbot.entity.keyboard.KeyboardType;
import ru.shepelevvp.project.editorbot.entity.redis.RedisKey;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.keyboard.KeyboardCallbackService;
import ru.shepelevvp.project.editorbot.service.redis.RedisService;
import ru.shepelevvp.project.editorbot.service.strategy.CallbackHandler;
import ru.shepelevvp.project.editorbot.service.strategy.timetable.cache.TimetableAdd_CacheService;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import static ru.shepelevvp.project.editorbot.service.data.CallbackData.TIMETABLE_ADD_HOUR;

@Component
@RequiredArgsConstructor
public class TimetableAddHour_CallbackHandler  implements CallbackHandler {

    private final RedisService redisService;
    private final AnswerMethodFactory answerMethodFactory;
    private final KeyboardCallbackService keyboardService;
    private final TimetableAdd_CacheService cacheService;

    @Override
    public boolean canHandle(String callbackData) {
        return callbackData.startsWith(TIMETABLE_ADD_HOUR) && callbackData.length() > TIMETABLE_ADD_HOUR.length();
    }

    @Override
    public BotApiMethod<?> handle(CallbackQuery callbackQuery, Bot bot) {
        Integer hour = Integer.valueOf(callbackQuery.getData().split("_")[3]);
        cacheService.saveHour(
                callbackQuery.getMessage().getChatId(),
                callbackQuery.getMessage().getMessageId(),
                hour
        );
//        RedisKey key = RedisKey.builder()
//                .chatId(callbackQuery.getMessage().getChatId())
//                .messageId(callbackQuery.getMessage().getMessageId())
//                .component(TIMETABLE_ADD_HOUR)
//                .build();
//        redisService.saveData(key.toString(), Integer.valueOf(callbackQuery.getData().split("_")[3]));
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                "Выбирите минуты",
                keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_ADD_HOUR)
        );
    }
}

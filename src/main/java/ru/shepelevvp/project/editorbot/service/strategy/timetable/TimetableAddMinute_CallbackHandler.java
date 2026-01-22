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
import ru.shepelevvp.project.editorbot.services.UserService;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import static ru.shepelevvp.project.editorbot.service.data.CallbackData.TIMETABLE_ADD_MINUTE;


@Component
@RequiredArgsConstructor
public class TimetableAddMinute_CallbackHandler implements CallbackHandler {

    private final AnswerMethodFactory answerMethodFactory;
    private final KeyboardCallbackService keyboardService;
    private final RedisService redisService;
    private final UserService userService;
    private final TimetableAdd_CacheService cacheService;


    @Override
    public boolean canHandle(String callbackData) {
        return callbackData.startsWith(TIMETABLE_ADD_MINUTE)
                && callbackData.length() > TIMETABLE_ADD_MINUTE.length();
    }

    @Override
    public BotApiMethod<?> handle(CallbackQuery callbackQuery, Bot bot) {
        Long chatId = callbackQuery.getMessage().getChatId();
        Integer minute = Integer.valueOf(callbackQuery.getData().split("_")[3]);
        cacheService.saveMinute(
                chatId,
                callbackQuery.getMessage().getMessageId(),
                minute
        );
        String messageText = "Выберете ученика";
        if (userService.existsByChatId(chatId)) {
            messageText = "У вас нет ни одного ученика";
        }
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                messageText,
                keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_ADD_MINUTE, callbackQuery)
        );
    }
}

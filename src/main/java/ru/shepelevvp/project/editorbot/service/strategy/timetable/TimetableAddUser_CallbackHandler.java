package ru.shepelevvp.project.editorbot.service.strategy.timetable;

import ch.qos.logback.classic.spi.IThrowableProxy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import ru.shepelevvp.project.editorbot.entity.dto.UserShortDto;
import ru.shepelevvp.project.editorbot.entity.dto.cache_dto.TimetableAdd_CacheDto;
import ru.shepelevvp.project.editorbot.entity.keyboard.KeyboardType;
import ru.shepelevvp.project.editorbot.entity.redis.RedisKey;
import ru.shepelevvp.project.editorbot.entity.timetable.Timetable;
import ru.shepelevvp.project.editorbot.entity.timetable.WeekDay;
import ru.shepelevvp.project.editorbot.repository.UserRepository;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.keyboard.KeyboardCallbackService;
import ru.shepelevvp.project.editorbot.service.redis.RedisService;
import ru.shepelevvp.project.editorbot.service.strategy.CallbackHandler;
import ru.shepelevvp.project.editorbot.service.strategy.timetable.cache.TimetableAdd_CacheService;
import ru.shepelevvp.project.editorbot.services.TimetableService;
import ru.shepelevvp.project.editorbot.services.UserService;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import java.util.UUID;

import static ru.shepelevvp.project.editorbot.service.data.CallbackData.*;
import static ru.shepelevvp.project.editorbot.service.data.CallbackData.TIMETABLE_ID;

@Component
@RequiredArgsConstructor
public class TimetableAddUser_CallbackHandler implements CallbackHandler {

    private final AnswerMethodFactory answerMethodFactory;
    private final KeyboardCallbackService keyboardService;
    private final RedisService redisService;
//    private final UserRepository userRepository;
    private final TimetableService timetableService;
    private final UserService userService;
    private final TimetableAdd_CacheService timetableAddCacheService;

    @Override
    public boolean canHandle(String callbackData) {
        return callbackData.startsWith(TIMETABLE_ADD_USER)
                && callbackData.length() > TIMETABLE_ADD_USER.length();
    }

    @Override
    public BotApiMethod<?> handle(CallbackQuery callbackQuery, Bot bot) {
        Long studentId = Long.valueOf(callbackQuery.getData().split("_")[3]);
        Long teacherId = callbackQuery.getMessage().getChatId();
        RedisKey keyUser = RedisKey.builder()
                .chatId(callbackQuery.getMessage().getChatId())
                .messageId(callbackQuery.getMessage().getMessageId())
                .component(TIMETABLE_ADD_USER)
                .build();
        redisService.saveData(keyUser.toString(), studentId);
        TimetableAdd_CacheDto dto = timetableAddCacheService.getTimetableAdd(teacherId,
                callbackQuery.getMessage().getMessageId());
        // todo заменить на кастомный эксепшн
        UserShortDto studentShortDto = userService.findUserShortDtoByChatId(studentId).orElseThrow(
                () -> new RuntimeException("Пользователь не найден")
        );
        Timetable timeTable = Timetable.builder()
                .weekDay(dto.weekDay())
                .hour(dto.hour())
                .minute(dto.minute())
                .title(studentShortDto.firstName() + " " + studentShortDto.lastName())
                .build();
        //todo транзакция?
        UUID timetableId = timetableService.save(timeTable);
        timetableService.addUserToTimetable(timetableId, studentId);
        timetableService.addUserToTimetable(timetableId, teacherId);
        RedisKey keyTimetableId = RedisKey.builder()
                .chatId(callbackQuery.getMessage().getChatId())
                .component(TIMETABLE_ID)
                .build();
        redisService.saveData(keyTimetableId.toString(), timetableId.toString());
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                "Успешно! Запись добавлена, теперь вы можете настроить описание и заголовок",
                keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_ADD_USER)
        );
    }
}

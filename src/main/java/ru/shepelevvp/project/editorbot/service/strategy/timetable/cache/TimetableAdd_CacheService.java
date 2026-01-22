package ru.shepelevvp.project.editorbot.service.strategy.timetable.cache;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.shepelevvp.project.editorbot.entity.dto.cache_dto.TimetableAdd_CacheDto;
import ru.shepelevvp.project.editorbot.entity.redis.RedisKey;
import ru.shepelevvp.project.editorbot.entity.timetable.WeekDay;
import ru.shepelevvp.project.editorbot.service.data.CallbackData;
import ru.shepelevvp.project.editorbot.service.redis.RedisService;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class TimetableAdd_CacheService {
    private final RedisService redisService;
    private static final Duration CACHE_TTL = Duration.ofHours(2);

    public void saveWeekday(Long chatId, Integer messageId, String weekday) {
        RedisKey key = RedisKey.builder()
                .chatId(chatId)
                .messageId(messageId)
                .component(CallbackData.TIMETABLE_ADD_WEEKDAY)
                .build();
        redisService.saveData(key.toString(), weekday, CACHE_TTL);
    }
    public void saveHour(Long chatId, Integer messageId, Integer hour) {
        RedisKey key = RedisKey.builder()
                .chatId(chatId)
                .messageId(messageId)
                .component(CallbackData.TIMETABLE_ADD_HOUR)
                .build();
        redisService.saveData(key.toString(), hour, CACHE_TTL);
    }
    public void saveMinute(Long chatId, Integer messageId, Integer minute) {
        RedisKey key = RedisKey.builder()
                .chatId(chatId)
                .messageId(messageId)
                .component(CallbackData.TIMETABLE_ADD_MINUTE)
                .build();
        redisService.saveData(key.toString(), minute, CACHE_TTL);
    }

    public WeekDay getWeekDay(Long chatId, Integer messageId) {
        RedisKey key = RedisKey.builder()
                .chatId(chatId)
                .messageId(messageId)
                .component(CallbackData.TIMETABLE_ADD_WEEKDAY)
                .build();
        String stringNum = redisService.getValue(key.toString(), String.class);
        return WeekDay.fromNumber(stringNum);
    }
    public Integer getHour(Long chatId, Integer messageId) {
        RedisKey key = RedisKey.builder()
                .chatId(chatId)
                .messageId(messageId)
                .component(CallbackData.TIMETABLE_ADD_HOUR)
                .build();
        return redisService.getValue(key.toString(), Integer.class);
    }
    public Integer getMinute(Long chatId, Integer messageId) {
        RedisKey key = RedisKey.builder()
                .chatId(chatId)
                .messageId(messageId)
                .component(CallbackData.TIMETABLE_ADD_MINUTE)
                .build();
        return redisService.getValue(key.toString(), Integer.class);
    }

    public TimetableAdd_CacheDto getTimetableAdd(Long chatId, Integer messageId) {
        return TimetableAdd_CacheDto.builder()
                .weekDay(getWeekDay(chatId, messageId))
                .hour(getHour(chatId, messageId))
                .minute(getMinute(chatId, messageId))
                .build();
    }

}

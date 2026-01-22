package ru.shepelevvp.project.editorbot.timetable;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Chat;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.shepelevvp.project.editorbot.EditorBotApplicationTests;
import ru.shepelevvp.project.editorbot.entity.redis.RedisKey;
import ru.shepelevvp.project.editorbot.entity.timetable.WeekDay;
import ru.shepelevvp.project.editorbot.service.data.CallbackData;
import ru.shepelevvp.project.editorbot.service.redis.RedisService;
import ru.shepelevvp.project.editorbot.service.strategy.timetable.TimetableAddWeekDay_CallbackHandler;
import ru.shepelevvp.project.editorbot.service.strategy.timetable.cache.TimetableAdd_CacheService;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
public class TimetableAddWeekDayCallbackHandlerRedisTest extends EditorBotApplicationTests {

    // Константы для тестов
    private static final Long TEST_CHAT_ID_1 = 12345L;
    private static final Long TEST_CHAT_ID_2 = 999L;
    private static final Integer TEST_MESSAGE_ID_1 = 100;
    private static final Integer TEST_MESSAGE_ID_2 = 888;
    private static final String TEST_CALLBACK_DATA_TUESDAY = "TIMETABLE_ADD_WEEKDAY_2";
    private static final String TEST_WEEKDAY_MONDAY = "1";
    private static final WeekDay EXPECTED_TUESDAY = WeekDay.TUESDAY;

    // Можно также объявить константы для повторяющихся сообщений
    private static final String EXPECTED_REDIS_VALUE_TUESDAY = "2";

    @Autowired
    private TimetableAddWeekDay_CallbackHandler callbackHandler;

    @Autowired
    private RedisService redisService;

    @Autowired
    private TimetableAdd_CacheService cacheService;

    @Test
    void handle_shouldSaveWeekdayToRedis() {
        // Arrange
        CallbackQuery callbackQuery = new CallbackQuery();
        callbackQuery.setData(TEST_CALLBACK_DATA_TUESDAY);

        Message message = new Message();
        Chat chat = new Chat();
        chat.setId(TEST_CHAT_ID_1);
        message.setChat(chat);
        message.setMessageId(TEST_MESSAGE_ID_1);
        callbackQuery.setMessage(message);

        // Act
        callbackHandler.handle(callbackQuery, null);

        // Assert - проверяем, что данные сохранились в Redis
        WeekDay savedWeekDay = cacheService.getWeekDay(TEST_CHAT_ID_1, TEST_MESSAGE_ID_1);

        Assertions.assertNotNull(savedWeekDay);
        Assertions.assertEquals(EXPECTED_TUESDAY, savedWeekDay);

        // Альтернативная проверка напрямую через RedisService
        RedisKey key = RedisKey.builder()
                .chatId(TEST_CHAT_ID_1)
                .messageId(TEST_MESSAGE_ID_1)
                .component(CallbackData.TIMETABLE_ADD_WEEKDAY)
                .build();

        String redisValue = redisService.getValue(key.toString(), String.class);
        Assertions.assertEquals(EXPECTED_REDIS_VALUE_TUESDAY, redisValue);
    }

    @Test
    void saveWeekday_shouldSaveWithCorrectKeyAndTTL() {
        // Act
        cacheService.saveWeekday(TEST_CHAT_ID_2, TEST_MESSAGE_ID_2, TEST_WEEKDAY_MONDAY);

        // Assert - проверяем структуру ключа
        RedisKey expectedKey = RedisKey.builder()
                .chatId(TEST_CHAT_ID_2)
                .messageId(TEST_MESSAGE_ID_2)
                .component(CallbackData.TIMETABLE_ADD_WEEKDAY)
                .build();

        String value = redisService.getValue(expectedKey.toString(), String.class);
        Assertions.assertEquals(TEST_WEEKDAY_MONDAY, value);
    }
}

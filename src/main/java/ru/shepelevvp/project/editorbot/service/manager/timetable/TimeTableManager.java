package ru.shepelevvp.project.editorbot.service.manager.timetable;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import ru.shepelevvp.project.editorbot.entity.keyboard.KeyboardType;
import ru.shepelevvp.project.editorbot.entity.redis.RedisKey;
import ru.shepelevvp.project.editorbot.entity.timetable.Timetable;
import ru.shepelevvp.project.editorbot.entity.timetable.WeekDay;
import ru.shepelevvp.project.editorbot.entity.user.Action;
import ru.shepelevvp.project.editorbot.entity.user.Role;
import ru.shepelevvp.project.editorbot.entity.user.User;
import ru.shepelevvp.project.editorbot.repository.DetailsRepository;
import ru.shepelevvp.project.editorbot.repository.TimetableRepository;
import ru.shepelevvp.project.editorbot.repository.UserRepository;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.factory.KeyboardFactory;
import ru.shepelevvp.project.editorbot.service.keyboard.KeyboardCallbackService;
import ru.shepelevvp.project.editorbot.service.manager.AbstractManager;
import ru.shepelevvp.project.editorbot.service.redis.RedisService;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import java.util.List;
import java.util.UUID;

import static ru.shepelevvp.project.editorbot.service.data.CallbackData.*;

@Slf4j
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class TimeTableManager extends AbstractManager {

    final AnswerMethodFactory answerMethodFactory;
    final KeyboardFactory keyboardFactory;
    final UserRepository userRepository;
    final TimetableRepository timetableRepository;
    final RedisService redisService;
    final DetailsRepository detailsRepository;
    final KeyboardCallbackService keyboardService;




    @Override
    public BotApiMethod<?> answerCommand(Message message, Bot bot) {
        return mainMenu(message);
    }

    @Override
    public BotApiMethod<?> answerMassage(Message message, Bot bot) {
        var user = userRepository.findUserByChatId(message.getChatId());
        try {
            bot.execute(answerMethodFactory.getDeleteMessage(
                    message.getChatId(), message.getMessageId() - 1
            ));
            bot.execute(answerMethodFactory.getSendMessage(
                    message.getChatId(),
                    "Значение успешно установлено",
                    null));
        } catch (TelegramApiException e) {
            log.error(e.getMessage());
        }
//        switch (user.getAction()) {
//            case SENDING_TITLE -> {
//                return setTitle(message, user);
//            }
//            case SENDING_DESCRIPTION -> {
//                return setDescription(message, user);
//            }
//        }
        return null;
    }

    @Override
    public BotApiMethod<?> answerCallbackQuery(CallbackQuery callbackQuery, Bot bot) {
        String callbackData = callbackQuery.getData();
        String[] splitCallbackData = callbackData.split("_");
        if (splitCallbackData.length > 1 && "add".equals(splitCallbackData[1])) {
            if (splitCallbackData.length == 1) {
                return add(callbackQuery);
            }
            switch (splitCallbackData[2]) {
                case WEEKDAY -> {
                    return addWeekDay(callbackQuery, splitCallbackData);
                }
                case HOUR -> {
                    return addHour(callbackQuery, splitCallbackData);
                }
                case MINUTE -> {
                    return addMinute(callbackQuery, splitCallbackData);
                }
                case USER -> {
                    return addUser(callbackQuery, splitCallbackData);
                }
                case TITLE -> {
                    return askTitle(callbackQuery, splitCallbackData);
                }
                case DESCRIPTION -> {
                    return askDescription(callbackQuery, splitCallbackData);
                }
            }

        }
        if (splitCallbackData.length > 1 && FINISH.equals(splitCallbackData[1])) {
            try {
                return finish(callbackQuery, splitCallbackData, bot);
            } catch (TelegramApiException e) {
                log.error(e.getMessage());
            }
        }
        if (splitCallbackData.length > 1 && BACK.equals(splitCallbackData[1])) {
            return back(callbackQuery, splitCallbackData);
        }
        switch (callbackData) {
            case TIMETABLE -> {
                return mainMenu(callbackQuery);
            }
            case TIMETABLE_SHOW -> {
                return show(callbackQuery);
            }
            case TIMETABLE_REMOVE -> {
                return remove(callbackQuery);
            }
            case TIMETABLE_1, TIMETABLE_2, TIMETABLE_3,
                 TIMETABLE_4, TIMETABLE_5, TIMETABLE_6,
                 TIMETABLE_7 -> {
                return showDay(callbackQuery);
            }
        }
        return null;
    }

    private BotApiMethod<?> setDescription(Message message, User user) {
//        user.setAction(Action.FREE);
        userRepository.save(user);
        String id = user.getUserDetails().getTimetableId();
        var timeTable = timetableRepository.findTimetableById(
                UUID.fromString(id)
        );
        timeTable.setDescription(message.getText());
        timetableRepository.save(timeTable);
        return back(message, id);
    }

    private BotApiMethod<?> setTitle(Message message, User user) {
//        user.setAction(Action.FREE);
        userRepository.save(user);
        String id = user.getUserDetails().getTimetableId();
        var timeTable = timetableRepository.findTimetableById(
                UUID.fromString(id)
        );
        timeTable.setTitle(message.getText());
        timetableRepository.save(timeTable);
        return back(message, id);
    }

    private BotApiMethod<?> askDescription(CallbackQuery callbackQuery, String[] splitCallbackData) {
        String id = splitCallbackData[3];
        var user = userRepository.findUserByChatId(callbackQuery.getMessage().getChatId());
//        user.setAction(Action.SENDING_DESCRIPTION);
        var details = user.getUserDetails();
        details.setTimetableId(id);
        detailsRepository.save(details);
        user.setUserDetails(details);
        userRepository.save(user);
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                "Введите описание:",
                keyboardFactory.getInlineKeyboard(
                        List.of("Назад"),
                        List.of(1),
                        List.of(TIMETABLE_BACK + id)
                )
        );
    }

    private BotApiMethod<?> askTitle(CallbackQuery callbackQuery, String[] splitCallbackData) {
        RedisKey keyTimetableId = RedisKey.builder()
                .chatId(callbackQuery.getMessage().getChatId())
                .messageId(callbackQuery.getMessage().getMessageId())
                .component(TIMETABLE_ID)
                .build();
//        String id = splitCallbackData[3];
        var user = userRepository.findUserByChatId(callbackQuery.getMessage().getChatId());
//        user.setAction(Action.SENDING_TITLE);
        var details = user.getUserDetails();
        details.setTimetableId(redisService.getValue(keyTimetableId.toString(), String.class));
//        details.setTimetableId(id);
        detailsRepository.save(details);
        user.setUserDetails(details);
        userRepository.save(user);
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                "Введите заголовок:",
                keyboardFactory.getInlineKeyboard(
                        List.of("Назад"),
                        List.of(1),
                        List.of(TIMETABLE_BACK)
                )
        );
    }

    private BotApiMethod<?> finish(CallbackQuery callbackQuery, String[] splitCallbackData, Bot bot)
            throws TelegramApiException {

        bot.execute(answerMethodFactory.getAnswerCallbackQuery(
                callbackQuery.getId(),
                "Процесс создания записи в расписании успешно завершен"
        ));
        return answerMethodFactory.getDeleteMessage(callbackQuery.getMessage().getChatId(),
                callbackQuery.getMessage().getMessageId());
    }


    private BotApiMethod<?> addWeekDay(CallbackQuery callbackQuery, String[] splitCallbackData) {
        RedisKey key = RedisKey.builder()
                .chatId(callbackQuery.getMessage().getChatId())
                .messageId(callbackQuery.getMessage().getMessageId())
                .component(TIMETABLE_ADD_WEEKDAY)
                .build();
        redisService.saveData(key.toString(), splitCallbackData[3]);
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                "Выберите час",
                keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_ADD_WEEKDAY)
        );
    }

    private BotApiMethod<?> addHour(CallbackQuery callbackQuery, String[] splitCallbackData) {
        RedisKey key = RedisKey.builder()
                .chatId(callbackQuery.getMessage().getChatId())
                .messageId(callbackQuery.getMessage().getMessageId())
                .component(TIMETABLE_ADD_HOUR)
                .build();
        redisService.saveData(key.toString(), Short.valueOf(splitCallbackData[3]));
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                "Выбирите минуты",
                keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_ADD_HOUR)
        );
    }

    private BotApiMethod<?> addMinute(CallbackQuery callbackQuery, String[] splitCallbackData) {
        RedisKey key = RedisKey.builder()
                .chatId(callbackQuery.getMessage().getChatId())
                .messageId(callbackQuery.getMessage().getMessageId())
                .component(TIMETABLE_ADD_MINUTE)
                .build();
        redisService.saveData(key.toString(), Short.valueOf(splitCallbackData[3]));

        String messageText = "Выберете ученика";
        if (userRepository.findUserByChatId(callbackQuery.getMessage().getChatId()) == null) {
            messageText = "У вас нет ни одного ученика";
        }
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                messageText,
                keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_ADD_MINUTE, callbackQuery)
        );
    }

    private BotApiMethod<?> addUser(CallbackQuery callbackQuery, String[] splitCallbackData) {
        var student = userRepository.findUserByChatId(Long.valueOf(splitCallbackData[3]));
        var teacher = userRepository.findUserByChatId(callbackQuery.getMessage().getChatId());
        RedisKey keyWeekDay = RedisKey.builder()
                .chatId(callbackQuery.getMessage().getChatId())
                .messageId(callbackQuery.getMessage().getMessageId())
                .component(TIMETABLE_ADD_WEEKDAY)
                .build();
        WeekDay weekDay = WeekDay.MONDAY;
        switch (redisService.getValue(keyWeekDay.toString(), String.class)) {
            case "2" -> weekDay = WeekDay.TUESDAY;
            case "3" -> weekDay = WeekDay.WEDNESDAY;
            case "4" -> weekDay = WeekDay.THURSDAY;
            case "5" -> weekDay = WeekDay.FRIDAY;
            case "6" -> weekDay = WeekDay.SATURDAY;
            case "7" -> weekDay = WeekDay.SUNDAY;
        }
        RedisKey keyHour = RedisKey.builder()
                .chatId(callbackQuery.getMessage().getChatId())
                .messageId(callbackQuery.getMessage().getMessageId())
                .component(TIMETABLE_ADD_HOUR)
                .build();
        RedisKey keyMinute = RedisKey.builder()
                .chatId(callbackQuery.getMessage().getChatId())
                .messageId(callbackQuery.getMessage().getMessageId())
                .component(TIMETABLE_ADD_MINUTE)
                .build();
        RedisKey keyUser = RedisKey.builder()
                .chatId(callbackQuery.getMessage().getChatId())
                .messageId(callbackQuery.getMessage().getMessageId())
                .component(TIMETABLE_ADD_USER)
                .build();
        redisService.saveData(keyUser.toString(), splitCallbackData[3]);
        RedisKey keyTitle = RedisKey.builder()
                .chatId(callbackQuery.getMessage().getChatId())
                .messageId(callbackQuery.getMessage().getMessageId())
                .component(TIMETABLE_ADD_TITLE)
                .build();
        redisService.saveData(keyTitle.toString(), "Какой-то текст");
        Timetable timeTable = Timetable.builder()
                .weekDay(weekDay)
                .hour(redisService.getValue(keyHour.toString(), Integer.class))
                .minute(redisService.getValue(keyMinute.toString(), Integer.class))
                .title(student.getUserDetails().getFirstName() + " " + student.getUserDetails().getLastName())
                .build();
//        timeTable.addUser(student);
//        timeTable.addUser(teacher);
//        timeTable.setTitle(user.getUserDetails().getFirstName());
        UUID timetableId = timetableRepository.save(timeTable).getId();
        RedisKey keyTimetableId = RedisKey.builder()
                .chatId(callbackQuery.getMessage().getChatId())
                .messageId(callbackQuery.getMessage().getMessageId())
                .component(TIMETABLE_ID)
                .build();
        redisService.saveData(keyTimetableId.toString(), timetableId.toString());
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                "Успешно! Запись добавлена, теперь вы можете настроить описание и заголовок",
                keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_ADD_USER)
        );
    }

    private BotApiMethod<?> back(Message message, String id) {
        return answerMethodFactory.getSendMessage(
                message.getChatId(),
                "Вы можете настроить описание и заголовок",
                keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_ADD_USER)
        );
    }

    private BotApiMethod<?> back(CallbackQuery callbackQuery, String[] splitCallbackData) {
        String id = splitCallbackData[2];
        var user = userRepository.findUserByChatId(callbackQuery.getMessage().getChatId());
//        user.setAction(Action.FREE);
        userRepository.save(user);
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                "Вы можете настроить описание и заголовок",
                keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_ADD_USER)
        );
    }


    private BotApiMethod<?> show(CallbackQuery callbackQuery) {
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                """
                        📆 Выберете день недели
                        """,
                keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_SHOW)
        );
    }

    private BotApiMethod<?> add(CallbackQuery callbackQuery) {
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                """
                        ✏️ Выберете день, в который хотите добавить занятие:
                        """,
                keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_ADD)
        );
    }

    private BotApiMethod<?> remove(CallbackQuery callbackQuery) {
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                """
                        ✂️ Выберете занятие, которое хотите удалить из вашего расписания
                        """,
                keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_REMOVE)
        );
    }

    private BotApiMethod<?> mainMenu(Message message) {
        var user = userRepository.findUserByChatId(message.getChatId());
        if (user.getRole() == Role.STUDENT) {
            return answerMethodFactory.getSendMessage(
                    message.getChatId(),
                    """
                            📆 Здесь вы можете управлять вашим расписание
                            """,
                    keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_MAIN_MENU_STUDENT)
            );
        }
        return answerMethodFactory.getSendMessage(
                message.getChatId(),
                """
                        📆 Здесь вы можете управлять вашим расписанием
                        """,
                keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_MAIN_MENU_TEACHER)
        );
    }

    private BotApiMethod<?> mainMenu(CallbackQuery callbackQuery) {
        var user = userRepository.findUserByChatId(callbackQuery.getMessage().getChatId());
        if (user.getRole() == Role.STUDENT) {
            return answerMethodFactory.getEditMessageText(
                    callbackQuery,
                    """
                            📆 Здесь вы можете управлять вашим расписание
                            """,
                    keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_MAIN_MENU_STUDENT)
            );
        }
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                """
                        📆 Здесь вы можете управлять вашим расписанием
                        """,
                keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_MAIN_MENU_TEACHER)
        );
    }

    private BotApiMethod<?> showDay(CallbackQuery callbackQuery) {
        Long chatId = callbackQuery.getMessage().getChatId();
        WeekDay weekDay = WeekDay.MONDAY;
        switch (callbackQuery.getData().split("_")[1]) {
            case "2" -> weekDay = WeekDay.TUESDAY;
            case "3" -> weekDay = WeekDay.WEDNESDAY;
            case "4" -> weekDay = WeekDay.THURSDAY;
            case "5" -> weekDay = WeekDay.FRIDAY;
            case "6" -> weekDay = WeekDay.SATURDAY;
            case "7" -> weekDay = WeekDay.SUNDAY;
        }
        List<Timetable> timetableList = timetableRepository.findAllByUsers_ChatIdAndWeekDayOrderByHourAscMinuteAsc(chatId, weekDay);
        StringBuilder text = new StringBuilder();
        if (timetableList == null || timetableList.isEmpty()) {
            text.append("У вас нет занятий в этот день!");
        } else {
            text.append("Ваши занятия сегодня:\n\n");
            for (Timetable t : timetableList) {
                text.append(t.getHour()).append(":").append(t.getMinute()).append(" - ").append(t.getTitle()).append("\n\n");
            }
        }
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                text.toString(),
                keyboardService.getInlineKeyboard(KeyboardType.TIMETABLE_SHOW_DAY)
        );
    }
}

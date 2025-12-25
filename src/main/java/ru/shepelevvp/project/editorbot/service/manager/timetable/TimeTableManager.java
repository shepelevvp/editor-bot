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
import ru.shepelevvp.project.editorbot.service.manager.AbstractManager;
import ru.shepelevvp.project.editorbot.service.redis.RedisService;
import ru.shepelevvp.project.editorbot.telegram.Bot;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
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
    final RedisTemplate<String, Object> redisTemplate;
    final RedisService redisService;
    final ObjectMapper objectMapper;
    private final DetailsRepository detailsRepository;

    public void saveData(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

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
        switch (user.getAction()) {
            case SENDING_TITLE -> {
                return setTitle(message, user);
            }
            case SENDING_DESCRIPTION -> {
                return setDescription(message, user);
            }
        }
        return null;
    }

    @Override
    public BotApiMethod<?> answerCallbackQuery(CallbackQuery callbackQuery, Bot bot) {
        String callbackData = callbackQuery.getData();
        String[] splitCallbackData = callbackData.split("_");
        if (splitCallbackData.length > 1 && "add".equals(splitCallbackData[1])) {
            if (splitCallbackData.length == 2 || splitCallbackData.length == 3) {
                return add(callbackQuery, splitCallbackData);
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
        user.setAction(Action.FREE);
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
        user.setAction(Action.FREE);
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
        user.setAction(Action.SENDING_DESCRIPTION);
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
        String id = splitCallbackData[3];
        var user = userRepository.findUserByChatId(callbackQuery.getMessage().getChatId());
        user.setAction(Action.SENDING_TITLE);
        var details = user.getUserDetails();
        details.setTimetableId(id);
        detailsRepository.save(details);
        user.setUserDetails(details);
        userRepository.save(user);
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                "Введите заголовок:",
                keyboardFactory.getInlineKeyboard(
                        List.of("Назад"),
                        List.of(1),
                        List.of(TIMETABLE_BACK + id)
                )
        );
    }

    private BotApiMethod<?> finish(CallbackQuery callbackQuery, String[] splitCallbackData, Bot bot)
            throws TelegramApiException {


        var timeTable = timetableRepository.findTimetableById(UUID.fromString(
                splitCallbackData[2]
        ));
        timeTable.setInCreation(false);
        timetableRepository.save(timeTable);

        bot.execute(answerMethodFactory.getAnswerCallbackQuery(
                callbackQuery.getId(),
                "Процесс создания записи в расписании успешно завершен"
        ));
        return answerMethodFactory.getDeleteMessage(callbackQuery.getMessage().getChatId(),
                callbackQuery.getMessage().getMessageId());
    }


    private BotApiMethod<?> addWeekDay(CallbackQuery callbackQuery, String[] splitCallbackData) {
        UUID uuid = UUID.fromString(splitCallbackData[4]);
//        RedisKey key = RedisKey.builder()
//                .chatId(callbackQuery.getMessage().getChatId())
//                .messageId(callbackQuery.getMessage().getMessageId())
//                .component(TIMETABLE)
//                .build();
//        saveData(key.toString(), TimetableAddWeekDayDto.builder()
//                .weekDay(splitCallbackData[3])
//                .build()
//        );
        var timetable = timetableRepository.findTimetableById(uuid);
        switch (splitCallbackData[3]) {
            case "1" -> timetable.setWeekDay(WeekDay.MONDAY);
            case "2" -> timetable.setWeekDay(WeekDay.TUESDAY);
            case "3" -> timetable.setWeekDay(WeekDay.WEDNESDAY);
            case "4" -> timetable.setWeekDay(WeekDay.THURSDAY);
            case "5" -> timetable.setWeekDay(WeekDay.FRIDAY);
            case "6" -> timetable.setWeekDay(WeekDay.SATURDAY);
            case "7" -> timetable.setWeekDay(WeekDay.SUNDAY);
        }
        List<String> buttonsData = new ArrayList<>();
        List<String> text = new ArrayList<>();
        for (int i = 0; i < 24; i++) {
            text.add(String.valueOf(i));
            buttonsData.add(TIMETABLE_ADD_HOUR + i + "_" + splitCallbackData[4]);
        }
        text.add("Назад");
        buttonsData.add(TIMETABLE_ADD + "_" + splitCallbackData[4]);
        timetableRepository.save(timetable);
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                "Выберите час",
                keyboardFactory.getInlineKeyboard(
                        text,
                        List.of(6, 6, 6, 6, 1),
                        buttonsData
                )
        );
    }

    private BotApiMethod<?> addHour(CallbackQuery callbackQuery, String[] splitCallbackData) {
        String uuid = splitCallbackData[4];
        Timetable timetable = timetableRepository.findTimetableById(UUID.fromString(uuid));
        timetable.setHour(Short.valueOf(splitCallbackData[3]));
//        RedisKey key = RedisKey.builder()
//                .chatId(callbackQuery.getMessage().getChatId())
//                .messageId(callbackQuery.getMessage().getMessageId())
//                .component(TIMETABLE)
//                .build();
//        String weekDay = redisService.getDto(key.toString(),
//                TimetableAddWeekDayDto.class).weekDay();

//        saveData(key.toString(), TimetableAddHourDto.builder()
//                .weekDay(weekDay)
//                .hour(Short.valueOf(splitCallbackData[3]))
//                .build()
//        );
        List<String> text = new ArrayList<>();
        List<String> data = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            text.add(String.valueOf(i*5));
            data.add(TIMETABLE_ADD_MINUTE + i*5 + "_" + uuid);
        }
        text.add("Назад");
        data.add(TIMETABLE_ADD_WEEKDAY);
        switch (timetable.getWeekDay()) {
            case MONDAY -> data.add(TIMETABLE_ADD_WEEKDAY + 1 + "_" + uuid);
            case TUESDAY -> data.add(TIMETABLE_ADD_WEEKDAY + 2 + "_" + uuid);
            case WEDNESDAY -> data.add(TIMETABLE_ADD_WEEKDAY + 3 + "_" + uuid);
            case THURSDAY -> data.add(TIMETABLE_ADD_WEEKDAY + 4 + "_" + uuid);
            case FRIDAY -> data.add(TIMETABLE_ADD_WEEKDAY + 5 + "_" + uuid);
            case SATURDAY -> data.add(TIMETABLE_ADD_WEEKDAY + 6 + "_" + uuid);
            case SUNDAY -> data.add(TIMETABLE_ADD_WEEKDAY + 7 + "_" + uuid);
        }
        timetableRepository.save(timetable);
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                "Выбирите минуты",
                keyboardFactory.getInlineKeyboard(
                        text,
                        List.of(6,6,1),
                        data
                )
        );
    }

    private BotApiMethod<?> addMinute(CallbackQuery callbackQuery, String[] splitCallbackData) {
        String id = splitCallbackData[4];
        var timeTable = timetableRepository.findTimetableById(UUID.fromString(id));
        List<String> text = new ArrayList<>();
        List<String> data = new ArrayList<>();
        List<Integer> cfg = new ArrayList<>();
        timeTable.setMinute(Short.valueOf(splitCallbackData[3]));
        int index = 0;
        var me = userRepository.findUserByChatId(callbackQuery.getMessage().getChatId());
        for (User user : me.getUsers()) {
            text.add(user.getUserDetails().getFirstName());
            data.add(TIMETABLE_ADD_USER + user.getChatId() + "_" + id);
            if (index == 5) {
                cfg.add(5);
                index = 0;
            } else {
                index += 1;
            }
        }
        if (index != 0) {
            cfg.add(index);
        }
        cfg.add(1);
        data.add(TIMETABLE_ADD + "_" + id);
        text.add("Назад");
        timetableRepository.save(timeTable);

        String messageText = "Выберете ученика";
        if (cfg.size() == 1) {
            messageText = "У вас нет ни одного ученика";
        }

        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                messageText,
                keyboardFactory.getInlineKeyboard(
                        text,
                        cfg,
                        data
                )
        );
    }

    private BotApiMethod<?> addUser(CallbackQuery callbackQuery, String[] splitCallbackData) {
        String id = splitCallbackData[4];
        var timeTable = timetableRepository.findTimetableById(UUID.fromString(id));
        var user = userRepository.findUserByChatId(Long.valueOf(splitCallbackData[3]));
        timeTable.addUser(user);
        timeTable.setTitle(user.getUserDetails().getFirstName());
        timetableRepository.save(timeTable);
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                "Успешно! Запись добавлена, теперь вы можете настроить описание и заголовок",
                keyboardFactory.getInlineKeyboard(
                        List.of("Изменить заголовок", "Изменить описание",
                                "Завершить создание"),
                        List.of(2, 1),
                        List.of(TIMETABLE_ADD_TITLE + id,
                                TIMETABLE_ADD_DESCRIPTION + id,
                                TIMETABLE_FINISH + id)
                )
        );
    }

    private BotApiMethod<?> back(Message message, String id) {
        return answerMethodFactory.getSendMessage(
                message.getChatId(),
                "Вы можете настроить описание и заголовок",
                keyboardFactory.getInlineKeyboard(
                        List.of("Изменить заголовок", "Изменить описание",
                                "Завершить создание"),
                        List.of(2, 1),
                        List.of(TIMETABLE_ADD_TITLE + id,
                                TIMETABLE_ADD_DESCRIPTION + id,
                                TIMETABLE_FINISH + id)
                )
        );
    }

    private BotApiMethod<?> back(CallbackQuery callbackQuery, String[] splitCallbackData) {
        String id = splitCallbackData[2];
        var user = userRepository.findUserByChatId(callbackQuery.getMessage().getChatId());
        user.setAction(Action.FREE);
        userRepository.save(user);
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                "Вы можете настроить описание и заголовок",
                keyboardFactory.getInlineKeyboard(
                        List.of("Изменить заголовок", "Изменить описание",
                                "Завершить создание"),
                        List.of(2, 1),
                        List.of(TIMETABLE_ADD_TITLE + id,
                                TIMETABLE_ADD_DESCRIPTION + id,
                                TIMETABLE_FINISH + id)
                )
        );
    }


    private BotApiMethod<?> show(CallbackQuery callbackQuery) {
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                """
                        📆 Выберете день недели
                        """,
                keyboardFactory.getInlineKeyboard(
                        List.of("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье",
                                "Назад"),
                        List.of(7, 1),
                        List.of(TIMETABLE_1, TIMETABLE_2, TIMETABLE_3, TIMETABLE_4, TIMETABLE_5, TIMETABLE_6, TIMETABLE_7,
                                TIMETABLE)
                )
        );
    }

    private BotApiMethod<?> add(CallbackQuery callbackQuery, String[] splitCallbackData) {
        String id;
        if (splitCallbackData.length == 2) {
            var timeTable = new Timetable();
            timeTable.addUser(userRepository.findUserByChatId(callbackQuery.getMessage().getChatId()));
            timeTable.setInCreation(true);
            id = timetableRepository.save(timeTable).getId().toString();
        } else {
            id = splitCallbackData[2];
        }
        List<String> data = new ArrayList<>();
        for (int i = 1; i <= 7; i++) {
            data.add(TIMETABLE_ADD_WEEKDAY + i + "_" + id);
        }
        data.add(TIMETABLE);
        RedisKey key = RedisKey.builder()
                .chatId(callbackQuery.getMessage().getChatId())
                .messageId(callbackQuery.getMessage().getMessageId())
                .component(TIMETABLE)
                .build();
        saveData(key.toString(), callbackQuery.getId());
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                """
                        ✏️ Выберете день, в который хотите добавить занятие:
                        """,
                keyboardFactory.getInlineKeyboard(
                        List.of("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье",
                                "Назад"),
                        List.of(7,1),
                        data
                )
        );
    }

    private BotApiMethod<?> remove(CallbackQuery callbackQuery) {
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                """
                        ✂️ Выберете занятие, которое хотите удалить из вашего расписания
                        """,
                keyboardFactory.getInlineKeyboard(
                        List.of("Назад"),
                        List.of(1),
                        List.of(TIMETABLE)
                )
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
                    keyboardFactory.getInlineKeyboard(
                            List.of("Показать мое расписание"),
                            List.of(1),
                            List.of(TIMETABLE_SHOW)
                    )
            );
        }
        return answerMethodFactory.getSendMessage(
                message.getChatId(),
                """
                        📆 Здесь вы можете управлять вашим расписанием
                        """,
                keyboardFactory.getInlineKeyboard(
                        List.of("Показать мое расписание",
                                "Удалить занятие", "Добавить занятие"),
                        List.of(1,2),
                        List.of(TIMETABLE_SHOW, TIMETABLE_REMOVE, TIMETABLE_ADD)
                )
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
                    keyboardFactory.getInlineKeyboard(
                            List.of("Показать мое расписание"),
                            List.of(1),
                            List.of(TIMETABLE_SHOW)
                    )
            );
        }
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                """
                        📆 Здесь вы можете управлять вашим расписанием
                        """,
                keyboardFactory.getInlineKeyboard(
                        List.of("Показать мое расписание",
                                "Удалить занятие", "Добавить занятие"),
                        List.of(1,2),
                        List.of(TIMETABLE_SHOW, TIMETABLE_REMOVE, TIMETABLE_ADD)
                )
        );
    }

    private BotApiMethod<?> showDay(CallbackQuery callbackQuery) {
        var user = userRepository.findUserByChatId(callbackQuery.getMessage().getChatId());
        WeekDay weekDay = WeekDay.MONDAY;
        switch (callbackQuery.getData().split("_")[1]) {
            case "2" -> weekDay = WeekDay.TUESDAY;
            case "3" -> weekDay = WeekDay.WEDNESDAY;
            case "4" -> weekDay = WeekDay.THURSDAY;
            case "5" -> weekDay = WeekDay.FRIDAY;
            case "6" -> weekDay = WeekDay.SATURDAY;
            case "7" -> weekDay = WeekDay.SUNDAY;
        }
        List<Timetable> timetableList = timetableRepository.findAllByUsersContainingAndWeekDay(user, weekDay);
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
                keyboardFactory.getInlineKeyboard(
                        List.of("Назад"),
                        List.of(1),
                        List.of(TIMETABLE_SHOW)
                )
        );
    }
}

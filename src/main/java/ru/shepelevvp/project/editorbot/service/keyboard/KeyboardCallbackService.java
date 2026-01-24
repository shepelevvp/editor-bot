package ru.shepelevvp.project.editorbot.service.keyboard;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import ru.shepelevvp.project.editorbot.entity.keyboard.Button;
import ru.shepelevvp.project.editorbot.entity.keyboard.KeyboardType;
import ru.shepelevvp.project.editorbot.entity.user.User;
import ru.shepelevvp.project.editorbot.repository.UserRepository;
import ru.shepelevvp.project.editorbot.service.factory.KeyboardBuilder;
import ru.shepelevvp.project.editorbot.service.factory.KeyboardFactory;

import java.util.ArrayList;
import java.util.List;

import static ru.shepelevvp.project.editorbot.service.data.CallbackData.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class KeyboardCallbackService {

    final KeyboardFactory keyboardFactory;
    final KeyboardBuilder keyboardBuilder;
    final UserRepository userRepository;

    public InlineKeyboardMarkup getInlineKeyboard(KeyboardType keyboardType, CallbackQuery callbackQuery) {
        switch (keyboardType) {

            case TIMETABLE_ADD_MINUTE -> {
                List<String> text = new ArrayList<>();
                List<String> data = new ArrayList<>();
                List<Integer> cfg = new ArrayList<>();
                int index = 0;
                var me = userRepository.findUserByChatId(callbackQuery.getMessage().getChatId());
                for (User user : me.getUsers()) {
                    text.add(user.getUserDetails().getFirstName());
                    data.add(TIMETABLE_ADD_USER + user.getChatId());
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
                data.add(TIMETABLE_ADD);
                text.add("Назад");

                return keyboardFactory.getInlineKeyboard(
                        text,
                        cfg,
                        data
                );
            }
        }
        return null;
    }

    public InlineKeyboardMarkup getInlineKeyboard(KeyboardType keyboardType) {
        switch (keyboardType) {
            case COMMAND_START -> {
                return keyboardBuilder
                        .row(Button.HELP, Button.FEEDBACK)
                        .row(Button.FEEDBACK, Button.HELP)
                        .row(Button.HELP_BACK)
                        .build();
//                return keyboardFactory.getInlineKeyboardForButton(
//                            List.of(Button.HELP, Button.FEEDBACK),
//                            List.of(2)
//                );
            }

            case PROFILE_REFRESH_TOKEN -> {
                return keyboardFactory.getInlineKeyboard(
                        List.of("Обновить токен"),
                        List.of(1),
                        List.of(PROFILE_REFRESH_TOKEN)
                );
            }

            case TIMETABLE_ADD -> {
                List<String> data = new ArrayList<>();
                for (int i = 1; i <= 7; i++) {
                    data.add(TIMETABLE_ADD_WEEKDAY + i);
                }
                data.add(TIMETABLE);
                return keyboardFactory.getInlineKeyboard(
                                List.of("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье",
                                        "Назад"),
                                List.of(7,1),
                                data
                        );
            }
            case TIMETABLE_ADD_HOUR -> {
                List<String> text = new ArrayList<>();
                List<String> data = new ArrayList<>();
                for (int i = 0; i < 12; i++) {
                    text.add(String.valueOf(i*5));
                    data.add(TIMETABLE_ADD_MINUTE + i*5);
                }
                text.add("Назад");
                data.add(TIMETABLE_ADD_WEEKDAY);
                return keyboardFactory.getInlineKeyboard(
                                text,
                                List.of(6,6,1),
                                data
                );
            }
            case TIMETABLE_ADD_USER -> {
                return keyboardFactory.getInlineKeyboard(
                        List.of("Изменить заголовок", "Изменить описание",
                                "Завершить создание"),
                        List.of(2, 1),
                        List.of(TIMETABLE_ADD_TITLE,
                                TIMETABLE_ADD_DESCRIPTION,
                                TIMETABLE_FINISH)
                );
            }
            case TIMETABLE_ADD_TITLE, TIMETABLE_ADD_DESCRIPTION -> {
                return keyboardFactory.getInlineKeyboard(
                        List.of("Назад"),
                        List.of(1),
                        List.of(TIMETABLE_BACK)
                );
            }
            case TIMETABLE_ADD_WEEKDAY -> {
                List<String> buttonsData = new ArrayList<>();
                List<String> text = new ArrayList<>();
                for (int i = 0; i < 24; i++) {
                    text.add(String.valueOf(i));
                    buttonsData.add(TIMETABLE_ADD_HOUR + i);
                }
                text.add("Назад");
                buttonsData.add(TIMETABLE_ADD);
                return keyboardFactory.getInlineKeyboard(
                                text,
                                List.of(6, 6, 6, 6, 1),
                                buttonsData
                );
            }
            case TIMETABLE_BACK  -> {
                return keyboardFactory.getInlineKeyboard(
                        List.of("Изменить заголовок", "Изменить описание",
                                "Завершить создание"),
                        List.of(2, 1),
                        List.of(TIMETABLE_ADD_TITLE,
                                TIMETABLE_ADD_DESCRIPTION,
                                TIMETABLE_FINISH)
                );
            }
            case TIMETABLE_MAIN_MENU_TEACHER -> {
                return keyboardFactory.getInlineKeyboard(
                        List.of("Показать мое расписание",
                                "Удалить занятие", "Добавить занятие"),
                        List.of(1,2),
                        List.of(TIMETABLE_SHOW, TIMETABLE_REMOVE, TIMETABLE_ADD)
                );
            }
            case TIMETABLE_MAIN_MENU_STUDENT -> {
                return keyboardFactory.getInlineKeyboard(
                        List.of("Показать мое расписание"),
                        List.of(1),
                        List.of(TIMETABLE_SHOW)
                );
            }
            case TIMETABLE_REMOVE -> {
                return keyboardFactory.getInlineKeyboard(
                        List.of("Назад"),
                        List.of(1),
                        List.of(TIMETABLE)
                );
            }
            case TIMETABLE_SHOW -> {
                return keyboardFactory.getInlineKeyboard(
                        List.of("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье",
                                "Назад"),
                        List.of(7, 1),
                        List.of(TIMETABLE_1, TIMETABLE_2, TIMETABLE_3, TIMETABLE_4, TIMETABLE_5, TIMETABLE_6, TIMETABLE_7,
                                TIMETABLE)
                );
            }
            case TIMETABLE_SHOW_DAY -> {
                return keyboardFactory.getInlineKeyboard(
                        List.of("Назад"),
                        List.of(1),
                        List.of(TIMETABLE_SHOW)
                );
            }
        }
        return null;
    }
}

package ru.shepelevvp.project.editorbot.service.strategy.timetable;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import ru.shepelevvp.project.editorbot.entity.keyboard.KeyboardType;
import ru.shepelevvp.project.editorbot.entity.timetable.Timetable;
import ru.shepelevvp.project.editorbot.entity.timetable.WeekDay;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.keyboard.KeyboardCallbackService;
import ru.shepelevvp.project.editorbot.service.strategy.CallbackHandler;
import ru.shepelevvp.project.editorbot.services.TimetableService;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import java.util.List;

import static ru.shepelevvp.project.editorbot.service.data.CallbackData.*;

@Component
@RequiredArgsConstructor
public class TimetableShowDay_CallbackHandler implements CallbackHandler {

    private final AnswerMethodFactory answerMethodFactory;
    private final KeyboardCallbackService keyboardService;
    private final TimetableService timetableService;

    @Override
    public boolean canHandle(String callbackData) {
        switch (callbackData) {
            case TIMETABLE_1, TIMETABLE_2, TIMETABLE_3,
                 TIMETABLE_4, TIMETABLE_5, TIMETABLE_6,
                 TIMETABLE_7 -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    @Override
    public BotApiMethod<?> handle(CallbackQuery callbackQuery, Bot bot) {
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
        List<Timetable> timetableList = timetableService.findAllByUsers_ChatIdAndWeekDayOrderByHourAscMinuteAsc(chatId, weekDay);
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

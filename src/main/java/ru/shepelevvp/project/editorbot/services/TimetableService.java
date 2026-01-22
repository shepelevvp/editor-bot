package ru.shepelevvp.project.editorbot.services;

import ru.shepelevvp.project.editorbot.entity.timetable.Timetable;
import ru.shepelevvp.project.editorbot.entity.timetable.WeekDay;

import java.util.List;
import java.util.UUID;

public interface TimetableService {
    void addUserToTimetable(UUID timetableId, Long userId);
    UUID save(Timetable timetable);
    void putDescriptionByTimetableId(UUID timetableId, String description);
    void putTitleByTimetableId(UUID timetableId, String title);
    List<Timetable> findAllByUsers_ChatIdAndWeekDayOrderByHourAscMinuteAsc(Long chatId, WeekDay weekDay);
    void removeUserFromTimetable(UUID timetableId, Long userId);

}

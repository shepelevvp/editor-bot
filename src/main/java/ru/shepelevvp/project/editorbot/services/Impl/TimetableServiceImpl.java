package ru.shepelevvp.project.editorbot.services.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.shepelevvp.project.editorbot.entity.timetable.Timetable;
import ru.shepelevvp.project.editorbot.entity.timetable.WeekDay;
import ru.shepelevvp.project.editorbot.repository.TimetableRepository;
import ru.shepelevvp.project.editorbot.services.TimetableService;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TimetableServiceImpl implements TimetableService {

    private final TimetableRepository timetableRepository;

    @Override
    @Transactional
    public void addUserToTimetable(UUID timetableId, Long userId){
        timetableRepository.addUserToTimetable(timetableId, userId);
    }

    @Override
    @Transactional
    public void removeUserFromTimetable(UUID timetableId, Long userId) {
        timetableRepository.removeUserFromTimetable(timetableId, userId);
    }

    @Override
    @Transactional
    public UUID save(Timetable timetable){
        return timetableRepository.save(timetable).getId();
    }

    @Override
    @Transactional
    public void putDescriptionByTimetableId(UUID timetableId, String description) {
        timetableRepository.putDescriptionByTimetableId(timetableId, description);
    }

    @Override
    @Transactional
    public void putTitleByTimetableId(UUID timetableId, String title) {
        timetableRepository.putTitleByTimetableId(timetableId, title);
    }

    @Override
    public List<Timetable> findAllByUsers_ChatIdAndWeekDayOrderByHourAscMinuteAsc(Long chatId, WeekDay weekDay) {
        return timetableRepository.findAllByUsers_ChatIdAndWeekDayOrderByHourAscMinuteAsc(chatId, weekDay);
    };
}

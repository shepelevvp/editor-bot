package ru.shepelevvp.project.editorbot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.shepelevvp.project.editorbot.entity.timetable.Timetable;
import ru.shepelevvp.project.editorbot.entity.timetable.WeekDay;
import ru.shepelevvp.project.editorbot.entity.user.User;

import java.util.List;
import java.util.UUID;

@Repository
public interface TimetableRepository extends JpaRepository<Timetable, UUID> {

    List<Timetable> findAllByUsersContainingAndWeekDay(User user, WeekDay weekDay);
    Timetable findTimetableById(UUID id);
}

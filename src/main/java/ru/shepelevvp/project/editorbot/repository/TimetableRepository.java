package ru.shepelevvp.project.editorbot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.shepelevvp.project.editorbot.entity.timetable.Timetable;
import ru.shepelevvp.project.editorbot.entity.timetable.WeekDay;

import java.util.List;
import java.util.UUID;

@Repository
public interface TimetableRepository extends JpaRepository<Timetable, UUID> {

    List<Timetable> findAllByUsers_ChatIdAndWeekDayOrderByHourAscMinuteAsc(Long chatId, WeekDay weekDay);
    Timetable findTimetableById(UUID id);

    @Modifying
    @Query(value = """
        INSERT INTO users_timetable (timetable_id, user_id) 
        VALUES (:timetableId, :userId)
        """, nativeQuery = true)
    void addUserToTimetable(@Param("timetableId") UUID timetableId,
                            @Param("userId") Long userId);
    @Modifying
    @Query(value = """
        DELETE FROM users_timetable 
        WHERE timetable_id = :timetableId AND user_id = :userId
        """, nativeQuery = true)
    void removeUserFromTimetable(@Param("timetableId") UUID timetableId,
                                 @Param("userId") Long userId);

    @Modifying
    @Query(value =
            """
            UPDATE timetable
            SET description = :description
            WHERE id = :timetableId
            """, nativeQuery = true
    )
    void putDescriptionByTimetableId(@Param("timetableId") UUID timetableId,
                                     @Param("description") String description);

    @Modifying
    @Query(value =
            """
            UPDATE timetable
            SET title = :title
            WHERE id = :timetableId
            """, nativeQuery = true
    )
    void putTitleByTimetableId(@Param("timetableId") UUID timetableId,
                                     @Param("title") String title);

}

package ru.shepelevvp.project.editorbot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.shepelevvp.project.editorbot.entity.user.UserDetails;

import java.util.UUID;

@Repository
public interface DetailsRepository extends JpaRepository<UserDetails, UUID> {

    @Modifying
    @Query("""
            UPDATE UserDetails ud
            SET ud.timetableId = :timetableId
            WHERE ud.id = (
                SELECT u.userDetails.id
                FROM User u
                WHERE u.chatId = :chatId
            )
            """
    )
    void addTimetableIdByChatId(@Param("timetableId") String timetableId,
                                @Param("chatId") Long chatId);
}

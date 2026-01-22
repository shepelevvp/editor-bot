package ru.shepelevvp.project.editorbot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.shepelevvp.project.editorbot.entity.dto.UserShortDto;
import ru.shepelevvp.project.editorbot.entity.user.Role;
import ru.shepelevvp.project.editorbot.entity.user.User;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    User findUserByChatId(Long chatId);
    User findUserByToken(String token);
    boolean existsByChatId(Long chatId);

    @Modifying
    @Query("""
            UPDATE User u
            SET u.token=:newToken
            WHERE u.chatId = :chatId
            """)
    int refreshToken(@Param("chatId") Long chatId, @Param("newToken") String newToken);

    @Query("""
            SELECT NEW ru.shepelevvp.project.editorbot.entity.dto.UserShortDto(
                u.token,
                ud.username,
                ud.firstName,
                ud.lastName,
                u.role
            )
            FROM User u
                LEFT JOIN u.userDetails ud
            WHERE u.chatId = :chatId
            """)
    Optional<UserShortDto> findUserShortDtoByChatId(@Param("chatId") Long chatId);

    @Query("SELECT u.role FROM User u WHERE u.chatId = :chatId")
    Role findRoleByChatId(@Param("chatId") Long chatId);


}

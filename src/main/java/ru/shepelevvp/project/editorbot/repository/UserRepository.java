package ru.shepelevvp.project.editorbot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.shepelevvp.project.editorbot.entity.user.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    User findUserByChatId(Long chatId);
    User findUserByToken(String token);
}

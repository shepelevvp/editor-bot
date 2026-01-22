package ru.shepelevvp.project.editorbot.services;

import ru.shepelevvp.project.editorbot.entity.dto.UserShortDto;
import ru.shepelevvp.project.editorbot.entity.user.Role;

import java.util.Optional;

public interface UserService {
    Optional<UserShortDto> findUserShortDtoByChatId(Long chatId);
    void refreshTokenOrThrow(Long chatId);
    Role findRoleByChatId(Long chatId);
    boolean existsByChatId(Long chatId);
}

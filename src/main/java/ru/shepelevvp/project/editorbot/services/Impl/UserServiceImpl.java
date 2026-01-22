package ru.shepelevvp.project.editorbot.services.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.shepelevvp.project.editorbot.entity.dto.UserShortDto;
import ru.shepelevvp.project.editorbot.entity.user.Role;
import ru.shepelevvp.project.editorbot.repository.UserRepository;
import ru.shepelevvp.project.editorbot.services.UserService;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class  UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public Optional<UserShortDto> findUserShortDtoByChatId(Long chatId) {
        return userRepository.findUserShortDtoByChatId(chatId);
    }

    @Override
    @Transactional
    public void refreshTokenOrThrow(Long chatId) {
        String newToken = UUID.randomUUID().toString();
        int refreshToken = userRepository.refreshToken(chatId, newToken);
        if (refreshToken == 0) {
            // todo обработать кастомным эксепшн
            throw new RuntimeException("Токен пользователя не обновлен");
        }
    }

    @Override
    public Role findRoleByChatId(Long chatId) {
        return userRepository.findRoleByChatId(chatId);
    }

    @Override
    public boolean existsByChatId(Long chatId) {
        return userRepository.existsByChatId(chatId);
    }
}

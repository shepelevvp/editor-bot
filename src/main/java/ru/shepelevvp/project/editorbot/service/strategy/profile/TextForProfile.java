package ru.shepelevvp.project.editorbot.service.strategy.profile;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.shepelevvp.project.editorbot.entity.dto.UserShortDto;
import ru.shepelevvp.project.editorbot.services.UserService;

@Component
@RequiredArgsConstructor
public class TextForProfile {

    private final UserService userService;

    public String getProfileText(Long chatId) {
        UserShortDto userShortDto = userService.findUserShortDtoByChatId(chatId).orElseThrow(
                () -> new RuntimeException("Пользователь не найден")
        );
        StringBuilder text = new StringBuilder("Профиль");
        if (userShortDto.userName() != null) {
            text.append("\nИмя пользователя - ").append(userShortDto.userName());
        } else {
            text.append("\nФамилия пользователя - ").append(userShortDto.firstName());
        }
        text.append("\nРоль - ").append(userShortDto.Role());
        text.append("\nВаш уникальный токен:\n").append(userShortDto.token());
        text.append("\n\nЭтот токен необходим для того, чтобы ученик" +
                " и преподаватель могли установить связь между собой");
        return text.toString();
    }

}

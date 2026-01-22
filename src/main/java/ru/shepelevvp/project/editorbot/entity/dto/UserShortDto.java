package ru.shepelevvp.project.editorbot.entity.dto;


import ru.shepelevvp.project.editorbot.entity.user.Role;

public record UserShortDto(
        String token,
        String userName,
        String firstName,
        String lastName,
        Role Role
) {
}

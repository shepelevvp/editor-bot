package ru.shepelevvp.project.editorbot.entity.exception;

import lombok.Getter;

@Getter
public class UserNotFoundException extends RuntimeException {
    private final Long chatId;
    public UserNotFoundException(String message, Long chatId) {
        super(message);
        this.chatId = chatId;
    }
}

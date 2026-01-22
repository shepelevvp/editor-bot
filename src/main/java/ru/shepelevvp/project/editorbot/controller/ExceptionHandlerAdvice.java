package ru.shepelevvp.project.editorbot.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import ru.shepelevvp.project.editorbot.entity.exception.UserNotFoundException;
import ru.shepelevvp.project.editorbot.util.TelegramUtil;

import java.util.Arrays;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class ExceptionHandlerAdvice {

    private final TelegramUtil telegramUtil;

    @ExceptionHandler(UserNotFoundException.class)
    public BotApiMethod<?> userNotFound(UserNotFoundException e) {
        log.debug("Пользователь не найден: {}. \nСообщение об ошибке: {}", e.getChatId(), e.getMessage());
        return SendMessage.builder()
                .chatId(e.getChatId())
                .text(String.format("Пользователь не найден: %s", e.getMessage()))
                .build();
    }

    @ExceptionHandler(Exception.class)
    public BotApiMethod<?> handleAllExceptions(Exception e) {
        String stackTrace = Arrays.toString(e.getStackTrace());
        log.error("Непредвиденная ошибка: {}\nStack trace: {}", e.getMessage(), stackTrace);
        return null;
    }
}

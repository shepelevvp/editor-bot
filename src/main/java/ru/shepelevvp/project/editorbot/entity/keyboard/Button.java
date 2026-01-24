package ru.shepelevvp.project.editorbot.entity.keyboard;

import lombok.Getter;

@Getter
public enum Button {
    HELP("Помощь"),
    HELP_BACK("Назад"),
    FEEDBACK("Обратная связь");

    private final String text;

    Button (String text) {
        this.text = text;
    }

}

package ru.shepelevvp.project.editorbot.service.factory;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import ru.shepelevvp.project.editorbot.entity.keyboard.Button;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class KeyboardBuilder {

    private final List<List<Button>> rows = new ArrayList<>();
    private final KeyboardFactory keyboardFactory;

    public KeyboardBuilder row(Button... buttons) {
        rows.add(Arrays.asList(buttons));
        return this;
    }

    public KeyboardBuilder row(List<Button> buttons) {
        rows.add(new ArrayList<>(buttons));
        return this;
    }

    public InlineKeyboardMarkup build() {
        List<Button> allButtons = rows.stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());

        List<Integer> configuration = rows.stream()
                .map(List::size)
                .filter(size -> size > 0)
                .collect(Collectors.toList());

        return keyboardFactory.getInlineKeyboardForButton(allButtons, configuration);
    }

}

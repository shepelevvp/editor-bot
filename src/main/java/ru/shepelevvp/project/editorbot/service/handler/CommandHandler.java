package ru.shepelevvp.project.editorbot.service.handler;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import ru.shepelevvp.project.editorbot.service.factory.KeyboardFactory;
import ru.shepelevvp.project.editorbot.service.manager.feedback.FeedbackManager;
import ru.shepelevvp.project.editorbot.service.manager.help.HelpManager;
import ru.shepelevvp.project.editorbot.service.manager.profile.ProfileManager;
import ru.shepelevvp.project.editorbot.service.manager.progres_control.ProgressControlManager;
import ru.shepelevvp.project.editorbot.service.manager.search.SearchManager;
import ru.shepelevvp.project.editorbot.service.manager.start.StartManager;
import ru.shepelevvp.project.editorbot.service.manager.task.TaskManager;
import ru.shepelevvp.project.editorbot.service.manager.timetable.TimeTableManager;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import static ru.shepelevvp.project.editorbot.service.data.Command.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class CommandHandler {

    final KeyboardFactory keyboardFactory;
    final FeedbackManager feedbackManager;
    final HelpManager helpManager;
    final StartManager startManager;
    final TimeTableManager timeTableManager;
    final TaskManager taskManager;
    final ProfileManager profileManager;
    final SearchManager searchManager;
    final ProgressControlManager progressControlManager;

    public BotApiMethod<?> answer(Message message, Bot bot) {
        String command = message.getText();
        switch (command) {
            case START_COMMAND -> {
                return startManager.answerCommand(message, bot);
            }
            case FEEDBACK_COMMAND -> {
                return feedbackManager.answerCommand(message, bot);

            }
            case HELP_COMMAND -> {
                return helpManager.answerCommand(message, bot);
            }
            case TIMETABLE -> {
                return timeTableManager.answerCommand(message, bot);
            }
            case TASK -> {
                return taskManager.answerCommand(message, bot);
            }
            case PROGRESS -> {
                return progressControlManager.answerCommand(message, bot);
            }
            case PROFILE -> {
                return profileManager.answerCommand(message, bot);
            }
            case SEARCH -> {
                return searchManager.answerCommand(message, bot);
            }
            default -> {
                return defaultAnswer(message);
            }
        }
    }

    private BotApiMethod<?> defaultAnswer(Message message) {
        return SendMessage.builder()
                .chatId(message.getChatId())
                .text("неподдерживаемая команда")
                .build();
    }
}

package ru.shepelevvp.project.editorbot.service.handler;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
//import ru.shepelevvp.project.editorbot.service.manager.auth.AuthManager;
import ru.shepelevvp.project.editorbot.service.manager.feedback.FeedbackManager;
import ru.shepelevvp.project.editorbot.service.manager.help.HelpManager;
import ru.shepelevvp.project.editorbot.service.manager.profile.ProfileManager;
import ru.shepelevvp.project.editorbot.service.manager.progres_control.ProgressControlManager;
import ru.shepelevvp.project.editorbot.service.manager.search.SearchManager;
import ru.shepelevvp.project.editorbot.service.manager.task.TaskManager;
import ru.shepelevvp.project.editorbot.service.manager.timetable.TimeTableManager;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import static ru.shepelevvp.project.editorbot.service.data.CallbackData.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class CallbackQueryHandler {

    final HelpManager helpManager;
    final FeedbackManager feedbackManager;
    final TimeTableManager timeTableManager;
    final TaskManager taskManager;
//    final AuthManager authManager;
    final SearchManager searchManager;
    final ProfileManager profileManager;
    final ProgressControlManager progressControlManager;

    public BotApiMethod<?> answer(CallbackQuery callbackQuery, Bot bot) {

        String callbackData = callbackQuery.getData();
        String keyWord = callbackData.split("_")[0];
        switch (keyWord) {
            case TIMETABLE -> {
                return timeTableManager.answerCallbackQuery(callbackQuery, bot);
            }
            case TASK -> {
                return taskManager.answerCallbackQuery(callbackQuery, bot);
            }
            case PROGRESS -> {
                return progressControlManager.answerCallbackQuery(callbackQuery, bot);
            }
//            case AUTH -> {
//                return authManager.answerCallbackQuery(callbackQuery, bot);
//            }
            case PROFILE -> {
                return profileManager.answerCallbackQuery(callbackQuery, bot);
            }
            case SEARCH -> {
                return searchManager.answerCallbackQuery(callbackQuery, bot);
            }
        }
        // заменил IF на SWITCH
//        if (TIMETABLE.equals(keyWord)) {
//            return timeTableManager.answerCallbackQuery(callbackQuery, bot);
//        }
//        if (TASK.equals(keyWord)) {
//            return taskManager.answerCallbackQuery(callbackQuery, bot);
//        }
//        if (PROGRESS.equals(keyWord)) {
//            return progressControlManager.answerCallbackQuery(callbackQuery, bot);
//        }
//        if (AUTH.equals(keyWord)) {
//            return authManager.answerCallbackQuery(callbackQuery, bot);
//        }
        switch (callbackData) {
            case HELP -> {
                return helpManager.answerCallbackQuery(callbackQuery, bot);
            }
            case FEEDBACK -> {
                return feedbackManager.answerCallbackQuery(callbackQuery, bot);
            }

        }
        return null;
    }
}

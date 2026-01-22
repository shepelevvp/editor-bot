package ru.shepelevvp.project.editorbot.service.handler;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;
import ru.shepelevvp.project.editorbot.repository.UserRepository;
import ru.shepelevvp.project.editorbot.service.manager.search.SearchManager;
import ru.shepelevvp.project.editorbot.service.manager.timetable.TimeTableManager;
import ru.shepelevvp.project.editorbot.telegram.Bot;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class MessageHandler {

    final SearchManager searchManager;
    final UserRepository userRepository;
    final TimeTableManager timetableManager;

    public BotApiMethod<?> answer(Message message, Bot bot) {
        var user = userRepository.findUserByChatId(message.getChatId());
//        switch (user.getAction()) {
//            case SENDING_TOKEN -> {
//                return searchManager.answerMassage(message, bot);
//            }
//            case SENDING_DESCRIPTION, SENDING_TITLE -> {
//                return timetableManager.answerMassage(message, bot);
//            }
//        }

        return null;
    }
}

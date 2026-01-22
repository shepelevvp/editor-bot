package ru.shepelevvp.project.editorbot.service.strategy.timetable;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
import ru.shepelevvp.project.editorbot.service.strategy.CallbackHandler;
import ru.shepelevvp.project.editorbot.telegram.Bot;

import static ru.shepelevvp.project.editorbot.service.data.CallbackData.TIMETABLE_FINISH;

@Slf4j
@Component
@RequiredArgsConstructor
public class TimetableFinish_CallbackHandler implements CallbackHandler {
    private final AnswerMethodFactory answerMethodFactory;

    @Override
    public boolean canHandle(String callbackData) {
        return callbackData.equals(TIMETABLE_FINISH);
    }

    @Override
    public BotApiMethod<?> handle(CallbackQuery callbackQuery, Bot bot) {
        try {
            bot.execute(answerMethodFactory.getAnswerCallbackQuery(
                    callbackQuery.getId(),
                    "Процесс создания записи в расписании успешно завершен"
            ));
        } catch (TelegramApiException e) {
            log.debug("Ошибка в TimetableFinish_CallbackHandler: " + e.getMessage());
        }
        return answerMethodFactory.getDeleteMessage(callbackQuery.getMessage().getChatId(),
                callbackQuery.getMessage().getMessageId());
    }
}

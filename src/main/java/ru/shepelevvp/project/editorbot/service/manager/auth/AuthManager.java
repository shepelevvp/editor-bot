//package ru.shepelevvp.project.editorbot.service.manager.auth;
//
//import lombok.AccessLevel;
//import lombok.RequiredArgsConstructor;
//import lombok.experimental.FieldDefaults;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
//import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
//import org.telegram.telegrambots.meta.api.objects.Message;
//import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
//import ru.shepelevvp.project.editorbot.entity.user.Action;
//import ru.shepelevvp.project.editorbot.entity.user.Role;
//import ru.shepelevvp.project.editorbot.repository.UserRepository;
//import ru.shepelevvp.project.editorbot.service.factory.AnswerMethodFactory;
//import ru.shepelevvp.project.editorbot.service.factory.KeyboardFactory;
//import ru.shepelevvp.project.editorbot.service.manager.AbstractManager;
//import ru.shepelevvp.project.editorbot.telegram.Bot;
//
//import java.util.List;
//import static ru.shepelevvp.project.editorbot.service.data.CallbackData.AUTH_TEACHER;
//import static ru.shepelevvp.project.editorbot.service.data.CallbackData.AUTH_STUDENT;
//
//
//@Service
//@FieldDefaults(level = AccessLevel.PRIVATE)
//@RequiredArgsConstructor
//@Slf4j
//public class AuthManager extends AbstractManager {
//
//    final UserRepository userRepository;
//    final AnswerMethodFactory answerMethodFactory;
//    final KeyboardFactory keyboardFactory;
//
//    @Override
//    public BotApiMethod<?> answerCommand(Message message, Bot bot) {
//        return null;
//    }
//
//    @Override
//    public BotApiMethod<?> answerMassage(Message message, Bot bot) {
//        Long chatId = message.getChatId();
//        var user = userRepository.findById(chatId).orElseThrow();
//        user.setAction(Action.AUTH);
//        userRepository.save(user);
//
//        return answerMethodFactory.getSendMessage(
//                chatId,
//                """
//                        Выбирите свою роль:
//                        """,
//                keyboardFactory.getInlineKeyboard(
//                        List.of("Ученик", "Учитель"),
//                        List.of(2),
//                        List.of(AUTH_STUDENT, AUTH_TEACHER)
//                )
//        );
//    }
//
//    @Override
//    public BotApiMethod<?> answerCallbackQuery(CallbackQuery callbackQuery, Bot bot) {
//        Long chatId = callbackQuery.getMessage().getChatId();
//        Integer messageId = callbackQuery.getMessage().getMessageId();
//        var user = userRepository.findById(chatId).orElseThrow();
//        if (AUTH_STUDENT.equals(callbackQuery.getData())) {
//            user.setRole(Role.STUDENT);
//        }
//        if (AUTH_TEACHER.equals(callbackQuery.getData())) {
//            user.setRole(Role.TEACHER);
//        }
//        user.setAction(Action.FREE);
//        userRepository.save(user);
//
//        try {
//            bot.execute(answerMethodFactory.getAnswerCallbackQuery(
//                    callbackQuery.getId(),
//                    """
//                            Авторизация прошла успешно, повторите предыдущий запрос
//                            """
//            ));
//        } catch (TelegramApiException e) {
//            log.error(e.getMessage());
//        }
//        return answerMethodFactory.getDeleteMessage(
//                chatId,
//                messageId
//        );
//    }
//}

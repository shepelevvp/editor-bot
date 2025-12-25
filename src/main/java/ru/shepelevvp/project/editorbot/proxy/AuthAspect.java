package ru.shepelevvp.project.editorbot.proxy;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;
import ru.shepelevvp.project.editorbot.entity.user.Action;
import ru.shepelevvp.project.editorbot.entity.user.Role;
import ru.shepelevvp.project.editorbot.entity.user.User;
import ru.shepelevvp.project.editorbot.repository.UserRepository;
import ru.shepelevvp.project.editorbot.service.manager.auth.AuthManager;
import ru.shepelevvp.project.editorbot.telegram.Bot;

@Aspect
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
@Order(100)
public class AuthAspect {
    final UserRepository userRepository;
    final AuthManager authManager;

    @Pointcut("execution(* ru.shepelevvp.project.editorbot.service.UpdateDispatcher.dispatch(..))")
    public void dispatchMethodPointcut() {}

    @Around("dispatchMethodPointcut()")
    public Object authMetodAdvice(ProceedingJoinPoint joinPoint) throws Throwable {
        Update update = (Update) joinPoint.getArgs()[0];
        User user;

        if (update.hasMessage()) {
            user = userRepository.findById(update.getMessage().getChatId()).orElseThrow();
        } else if (update.hasCallbackQuery()) {
            user = userRepository.findById(update.getCallbackQuery()
                    .getMessage().getChatId()).orElseThrow();
        } else {
            return joinPoint.proceed();
        }

        if (user.getRole() != Role.UNKNOWN || user.getAction() == Action.AUTH) {
            return joinPoint.proceed();
        }

        return authManager.answerMassage(update.getMessage(), (Bot) joinPoint.getArgs()[1]);
    }
}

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
import ru.shepelevvp.project.editorbot.entity.redis.RedisKey;
import ru.shepelevvp.project.editorbot.entity.user.Action;
import ru.shepelevvp.project.editorbot.entity.user.Role;
import ru.shepelevvp.project.editorbot.entity.user.User;
import ru.shepelevvp.project.editorbot.repository.UserRepository;
//import ru.shepelevvp.project.editorbot.service.manager.auth.AuthManager;
import ru.shepelevvp.project.editorbot.service.CallbackDispatcher;
import ru.shepelevvp.project.editorbot.service.redis.RedisService;
import ru.shepelevvp.project.editorbot.service.strategy.auth.Auth_MessageHandler;
import ru.shepelevvp.project.editorbot.telegram.Bot;

@Aspect
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
@Order(100)
public class AuthAspect {
    final UserRepository userRepository;
    final Auth_MessageHandler auth_MessageHandler;
    final RedisService redisService;
    final CallbackDispatcher callbackDispatcher;
//    final AuthManager authManager;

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
        Action action = Action.FREE;
        RedisKey key = RedisKey.builder()
                .chatId(user.getChatId())
                .component(Action.ACTION_REDIS.toString())
                .build();
        if (redisService.getValue(key.toString(), Action.class) != null) {
            action = redisService.getValue(key.toString(), Action.class);
        }

        if (user.getRole() == Role.UNKNOWN || auth_MessageHandler.canHandle(action)) {
//            Long chatId = update.getMessage().getChatId();
//            System.out.println(chatId);
//            return auth_MessageHandler.handle(update.getMessage(), (Bot) joinPoint.getArgs()[1]);
            if (update.hasMessage()) {
                return auth_MessageHandler.handle(update.getMessage(), (Bot) joinPoint.getArgs()[1]);
            } else {
                return joinPoint.proceed();
            }
        }
        return joinPoint.proceed();
//        Long chatId = update.getMessage().getChatId();
//        System.out.println(chatId);
//        return auth_MessageHandler.handle(update.getMessage(), (Bot) joinPoint.getArgs()[1]);
//        return authManager.answerMassage(update.getMessage(), (Bot) joinPoint.getArgs()[1]);
    }
}

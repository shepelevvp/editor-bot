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
import org.telegram.telegrambots.meta.api.objects.User;
import ru.shepelevvp.project.editorbot.entity.redis.RedisKey;
import ru.shepelevvp.project.editorbot.entity.user.Action;
import ru.shepelevvp.project.editorbot.entity.user.Role;
import ru.shepelevvp.project.editorbot.entity.user.UserDetails;
import ru.shepelevvp.project.editorbot.repository.DetailsRepository;
import ru.shepelevvp.project.editorbot.repository.UserRepository;
import ru.shepelevvp.project.editorbot.service.redis.RedisService;

import java.time.LocalDateTime;

@Component
@Aspect
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Order(10)
public class UserCreationAspect {

    final UserRepository userRepository;
    final DetailsRepository detailsRepository;
    final RedisService redisService;

    @Pointcut("execution(* ru.shepelevvp.project.editorbot.service.UpdateDispatcher.dispatch(..))")
    public void dispatchMethodPointcut() {}

    @Around("dispatchMethodPointcut()")
    public Object dispatchMethodAdvice(ProceedingJoinPoint joinPoint) throws Throwable {
        Update update = (Update) joinPoint.getArgs()[0];
        User tegragramUser;

        if (update.hasMessage()) {
            tegragramUser = update.getMessage().getFrom();
        } else if (update.hasCallbackQuery()) {
            tegragramUser = update.getCallbackQuery().getFrom();
        } else {
            return joinPoint.proceed();
        }

        if (userRepository.existsById(tegragramUser.getId())) {
            return joinPoint.proceed();
        }

        UserDetails details = UserDetails.builder()
                .firstName(tegragramUser.getFirstName())
                .lastName(tegragramUser.getLastName())
                .username(tegragramUser.getUserName())
                .registratAt(LocalDateTime.now())
                .build();
        detailsRepository.save(details);

        ru.shepelevvp.project.editorbot.entity.user.User newUser =
                ru.shepelevvp.project.editorbot.entity.user.User.builder()
                        .chatId(tegragramUser.getId())
                        .role(Role.UNKNOWN)
                        .userDetails(details)
                        .build();
        RedisKey keyActionId = RedisKey.builder()
                .chatId(tegragramUser.getId())
                .component(Action.ACTION_REDIS.toString())
                .build();
        redisService.saveData(keyActionId.toString(), Action.FREE);
        userRepository.save(newUser);
        return joinPoint.proceed();
    }

}

package ru.shepelevvp.project.editorbot;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.data.redis.core.RedisTemplate;
import ru.shepelevvp.project.editorbot.telegram.TelegramProperties;

@SpringBootApplication
@EnableConfigurationProperties(TelegramProperties.class)
@EnableAspectJAutoProxy
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);



    }

    @Bean
    public CommandLineRunner testRedis(RedisTemplate<String, Object> redisTemplate) {
        return args -> {
            System.out.println("RedisTemplate создан успешно!");
            redisTemplate.opsForValue().set("test", "Redis работает!");
            System.out.println("Тестовое значение: " +
                    redisTemplate.opsForValue().get("test"));
        };
    }

}

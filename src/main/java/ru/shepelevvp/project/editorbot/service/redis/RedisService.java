package ru.shepelevvp.project.editorbot.service.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RedisService {

    private final RedisTemplate<String, Object> redisTemplate;
//    private final ObjectMapper objectMapper;

    public <T> void saveData(String key, T value) {
        redisTemplate.opsForValue().set(key, value, 20, TimeUnit.MINUTES);
    }

    public <T> void saveData(String key, T value, Duration timeout) {
        redisTemplate.opsForValue().set(key, value, timeout);
    }

//    // Получить значение как Object
//    public Object getValue(String key) {
//        return redisTemplate.opsForValue().get(key);
//    }

    // Получить значение с приведением типа
    @SuppressWarnings("unchecked")
    public <T> T getValue(String key, Class<T> clazz) {
        Object value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            return null;
        }

        if (clazz.isEnum()) {
            String stringValue = value.toString();
            @SuppressWarnings("unchecked")
            T enumValue = (T) Enum.valueOf((Class<Enum>) clazz, stringValue);
            return enumValue;
        }
        // Безопасная проверка типа
        if (!clazz.isInstance(value)) {
            throw new ClassCastException(
                    String.format("Value for key '%s' is of type %s, not %s",
                            key, value.getClass().getName(), clazz.getName())
            );
        }
        return (T) value;
    }

//    public <T> T getDto(String key, Class<T> dtoClass) {
//        Object value = redisTemplate.opsForValue().get(key);
//
//        if (value == null) {
//            return null;
//        }
//
//        // Если значение уже нужного типа
//        if (dtoClass.isInstance(value)) {
//            return dtoClass.cast(value);
//        }
//
//        // Если значение String (JSON), десериализуем
//        if (value instanceof String jsonString) {
//            try {
//                return objectMapper.readValue(jsonString, dtoClass);
//            } catch (Exception e) {
//                throw new RuntimeException("Ошибка десериализации JSON", e);
//            }
//        }
//
//        // Если что-то ещё
//        throw new ClassCastException("Не могу преобразовать " + value.getClass() + " в " + dtoClass);
//    }

//    // Получить значение как String
//    public String getValueAsString(String key) {
//        Object value = redisTemplate.opsForValue().get(key);
//
//        return value != null ? value.toString() : null;
//    }
}
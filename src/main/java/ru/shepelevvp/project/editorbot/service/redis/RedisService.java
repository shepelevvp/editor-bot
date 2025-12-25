package ru.shepelevvp.project.editorbot.service.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class RedisService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    // Получить значение как Object
    public Object getValue(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    // Получить значение с приведением типа
    @SuppressWarnings("unchecked")
    public <T> T getValue(String key, Class<T> clazz) {
        Object value = redisTemplate.opsForValue().get(key);
        return value != null ? (T) value : null;
    }

    public <T> T getDto(String key, Class<T> dtoClass) {
        Object value = redisTemplate.opsForValue().get(key);

        if (value == null) {
            return null;
        }

        // Если значение уже нужного типа
        if (dtoClass.isInstance(value)) {
            return dtoClass.cast(value);
        }

        // Если значение String (JSON), десериализуем
        if (value instanceof String jsonString) {
            try {
                return objectMapper.readValue(jsonString, dtoClass);
            } catch (Exception e) {
                throw new RuntimeException("Ошибка десериализации JSON", e);
            }
        }

        // Если что-то ещё
        throw new ClassCastException("Не могу преобразовать " + value.getClass() + " в " + dtoClass);
    }

    // Получить значение как String
    public String getValueAsString(String key) {
        Object value = redisTemplate.opsForValue().get(key);
        return value != null ? value.toString() : null;
    }
}
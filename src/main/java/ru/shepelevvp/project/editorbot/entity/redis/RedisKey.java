package ru.shepelevvp.project.editorbot.entity.redis;

import lombok.Builder;
import lombok.NonNull;

@Builder
public class RedisKey {
    @NonNull String component;  // Lombok проверит на null
    @NonNull Long chatId;       // Lombok проверит на null
    Integer messageId;

    @Override
    public String toString() {
        return messageId != null
                ? String.format("%d:%d:%s", chatId, messageId, component)
                : String.format("%d:%s", chatId, component);
    }
}

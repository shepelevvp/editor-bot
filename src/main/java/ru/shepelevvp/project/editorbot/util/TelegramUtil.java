package ru.shepelevvp.project.editorbot.util;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
public class TelegramUtil {

    public Long extractChatIdFromUpdate(Update update) {
        if (update == null) {
            return null;
        }

        // 1. Обычное сообщение
        if (update.hasMessage()) {
            return update.getMessage().getChatId();
        }

        // 2. Callback от кнопки
        if (update.hasCallbackQuery()) {
            var callback = update.getCallbackQuery();
            // У callbackQuery может быть message (если кнопка была под сообщением)
            // Или может быть только from (если это inline-кнопка)
            if (callback.getMessage() != null) {
                return callback.getMessage().getChatId();
            }
            // Для inline-кнопок можно отправить ответ в личку
            if (callback.getFrom() != null) {
                return callback.getFrom().getId();
            }
        }

        // 3. Редактированное сообщение
        if (update.hasEditedMessage()) {
            return update.getEditedMessage().getChatId();
        }

        // 4. Пост в канале
        if (update.hasChannelPost()) {
            return update.getChannelPost().getChatId();
        }

        // 5. Редактированный пост в канале
        if (update.hasEditedChannelPost()) {
            return update.getEditedChannelPost().getChatId();
        }

        // 6. Изменение статуса в чате
        if (update.hasMyChatMember()) {
            return update.getMyChatMember().getChat().getId();
        }

        // 7. Изменение статуса участника
        if (update.hasChatMember()) {
            return update.getChatMember().getChat().getId();
        }

        // 8. Запрос на вступление в чат
        if (update.hasChatJoinRequest()) {
            return update.getChatJoinRequest().getChat().getId();
        }

        // 9. Для остальных типов (inlineQuery, shippingQuery и т.д.)
        // можно получить userId из from
        if (update.hasInlineQuery()) {
            return update.getInlineQuery().getFrom().getId();
        }
        if (update.hasShippingQuery()) {
            return update.getShippingQuery().getFrom().getId();
        }
        if (update.hasPreCheckoutQuery()) {
            return update.getPreCheckoutQuery().getFrom().getId();
        }

        return null;
    }
}

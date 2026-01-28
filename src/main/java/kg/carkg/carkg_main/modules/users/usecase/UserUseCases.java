package kg.carkg.carkg_main.modules.users.usecase;

import kg.carkg.carkg_main.modules.users.dto.TelegramUpsertResponse;

public interface UserUseCases {
    TelegramUpsertResponse upsertTelegramUser(Long telegramUserId, Long chatId, String username);
    Long upsertByPhone(String phone, String whatsapp);
}

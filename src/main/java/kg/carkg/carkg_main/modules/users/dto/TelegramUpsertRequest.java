package kg.carkg.carkg_main.modules.users.dto;

import jakarta.validation.constraints.NotNull;

public record TelegramUpsertRequest(
        @NotNull Long telegramUserId,
        Long chatId,
        String username
) {}

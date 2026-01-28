package kg.carkg.carkg_main.modules.wheels.dto.internal;

import jakarta.validation.constraints.NotNull;

public record CreateDraftRequest(
        @NotNull Long telegramUserId,
        @NotNull Long dealerId
) {}

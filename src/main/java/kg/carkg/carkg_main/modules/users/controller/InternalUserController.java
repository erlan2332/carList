package kg.carkg.carkg_main.modules.users.controller;

import jakarta.validation.Valid;
import kg.carkg.carkg_main.modules.users.dto.TelegramUpsertRequest;
import kg.carkg.carkg_main.modules.users.dto.TelegramUpsertResponse;
import kg.carkg.carkg_main.modules.users.usecase.UserUseCases;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/users")
@RequiredArgsConstructor
public class InternalUserController {

    private final UserUseCases userUseCases;

    @PostMapping("/telegram/upsert")
    public TelegramUpsertResponse upsert(@RequestBody @Valid TelegramUpsertRequest req) {
        return userUseCases.upsertTelegramUser(req.telegramUserId(), req.chatId(), req.username());
    }
}

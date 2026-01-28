package kg.carkg.carkg_main.modules.users.usecase.impl;

import kg.carkg.carkg_main.modules.users.domain.entity.User;
import kg.carkg.carkg_main.modules.users.dto.TelegramUpsertResponse;
import kg.carkg.carkg_main.modules.users.repository.UserRepository;
import kg.carkg.carkg_main.modules.users.usecase.UserUseCases;
import kg.carkg.carkg_main.shared.common.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class UserUseCasesImpl implements UserUseCases {

    private final UserRepository userRepository;

    public UserUseCasesImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public TelegramUpsertResponse upsertTelegramUser(Long telegramUserId, Long chatId, String username) {
        if (telegramUserId == null) {
            throw new BadRequestException("telegramUserId is required");
        }

        User u = userRepository.findByTelegramUserId(telegramUserId)
                .orElseGet(() -> User.builder()
                        .telegramUserId(telegramUserId)
                        .createdAt(Instant.now())
                        .build());

        u.setChatId(chatId);
        u.setUsername((username == null || username.isBlank()) ? null : username.trim());

        u = userRepository.save(u);
        return new TelegramUpsertResponse(u.getId());
    }

    @Override
    @Transactional
    public Long upsertByPhone(String phone, String whatsapp) {
        String p = normalizePhoneRequired(phone);
        String w = normalizePhoneOptional(whatsapp);

        User u = userRepository.findByPhone(p)
                .orElseGet(() -> User.builder()
                        .createdAt(Instant.now())
                        .build());

        // важно: не трогаем telegramUserId вообще (он может быть null или уже задан)
        u.setPhone(p);
        u.setWhatsapp(w); // если null — очистит whatsapp

        u = userRepository.save(u);
        return u.getId();
    }

    private String normalizePhoneRequired(String s) {
        String x = normalizePhoneOptional(s);
        if (x == null) throw new BadRequestException("phone is required");
        return x;
    }

    private String normalizePhoneOptional(String s) {
        if (s == null) return null;
        String x = s.trim();
        if (x.isBlank()) return null;

        // оставляем только цифры и "+"
        x = x.replaceAll("[^0-9+]", "");

        // если после чистки пусто — считаем отсутствующим
        if (x.isBlank()) return null;

        return x;
    }
}

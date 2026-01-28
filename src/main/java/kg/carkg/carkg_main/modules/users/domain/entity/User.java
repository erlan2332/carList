package kg.carkg.carkg_main.modules.users.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "users", indexes = {
        @Index(name = "ix_users_tg_user", columnList = "telegramUserId", unique = true),
        @Index(name = "ix_users_phone", columnList = "phone", unique = true)
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class User {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ✅ теперь НЕ обязателен (для wizard по телефону)
    @Column(unique = true, nullable = true)
    private Long telegramUserId;

    @Column(length = 120)
    private String username;

    private Long chatId;

    // ✅ телефон (уникальный, но может быть null у телеграм-юзеров)
    @Column(length = 40, unique = true)
    private String phone;

    @Column(length = 40)
    private String whatsapp;

    @Column(nullable = false)
    private Instant createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = Instant.now();
    }
}

package kg.carkg.carkg_main.modules.users.repository;

import kg.carkg.carkg_main.modules.users.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByTelegramUserId(Long telegramUserId);
    Optional<User> findByPhone(String phone);
    boolean existsByTelegramUserId(Long telegramUserId);
}

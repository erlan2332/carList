package kg.carkg.carkg_main.modules.dealers.repository;

import kg.carkg.carkg_main.modules.dealers.domain.entity.Dealer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DealerRepository extends JpaRepository<Dealer, Long> {
    Optional<Dealer> findBySlug(String slug);
    long countByActiveTrue();
}

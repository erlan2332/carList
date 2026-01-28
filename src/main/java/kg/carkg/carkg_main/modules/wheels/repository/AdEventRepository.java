package kg.carkg.carkg_main.modules.wheels.repository;

import kg.carkg.carkg_main.modules.wheels.domain.entity.AdEvent;
import kg.carkg.carkg_main.modules.wheels.domain.enums.EventType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;

public interface AdEventRepository extends JpaRepository<AdEvent, Long> {
    long countByAdIdAndTypeAndCreatedAtAfter(Long adId, EventType type, Instant after);
}

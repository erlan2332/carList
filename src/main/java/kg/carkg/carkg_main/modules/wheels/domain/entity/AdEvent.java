package kg.carkg.carkg_main.modules.wheels.domain.entity;

import jakarta.persistence.*;
import kg.carkg.carkg_main.modules.wheels.domain.enums.EventType;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "ad_events", indexes = @Index(name = "ix_ad_events_ad_time", columnList = "ad_id,createdAt"))
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class AdEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long adId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EventType type;

    @Column(length = 40)
    private String source;

    @Column(nullable = false)
    private Instant createdAt;
}

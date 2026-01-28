package kg.carkg.carkg_main.modules.stats.visits.domain.entity;

import jakarta.persistence.*;
import kg.carkg.carkg_main.modules.stats.visits.domain.enums.VisitType;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "visit_events", indexes = {
        @Index(name = "ix_visit_type_time", columnList = "type,createdAt"),
        @Index(name = "ix_visit_dealer_time", columnList = "dealerSlug,createdAt"),
        @Index(name = "ix_visit_visitor_time", columnList = "visitorId,createdAt")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class VisitEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VisitType type;

    @Column(length = 180)
    private String dealerSlug; // только для DEALER_PAGE

    @Column(nullable = false, length = 80)
    private String visitorId;  // uuid из фронта (localStorage)

    @Column(nullable = false)
    private Instant createdAt;
}

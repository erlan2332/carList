package kg.carkg.carkg_main.outbox;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "outbox_messages")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class OutboxMessage {

    public enum Status { NEW, PROCESSING, SENT, FAILED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "aggregate_type", nullable = false, length = 50)
    private String aggregateType; // "AD"

    @Column(name = "aggregate_id", nullable = false)
    private Long aggregateId;     // adId

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;     // "AD_PUBLISHED"

    @Column(name = "payload", nullable = false, columnDefinition = "text")
    private String payload;       // JSON

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private Status status;

    @Column(name = "attempts", nullable = false)
    private int attempts;

    @Column(name = "next_attempt_at", nullable = false)
    private Instant nextAttemptAt;

    @Column(name = "locked_until")
    private Instant lockedUntil;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "last_error", columnDefinition = "text")
    private String lastError;
}

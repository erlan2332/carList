package kg.carkg.carkg_main.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OutboxService {

    private final OutboxRepository repo;
    private final ObjectMapper om = new ObjectMapper(); // можно вынести в бин

    @Transactional
    public Long enqueueAdPublished(Long adId) {
        String payload;
        try {
            payload = om.writeValueAsString(Map.of("adId", adId));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        OutboxMessage msg = OutboxMessage.builder()
                .aggregateType("AD")
                .aggregateId(adId)
                .eventType("AD_PUBLISHED")
                .payload(payload)
                .status(OutboxMessage.Status.NEW)
                .attempts(0)
                .createdAt(Instant.now())
                .nextAttemptAt(Instant.now())
                .build();

        try {
            return repo.save(msg).getId();
        } catch (DataIntegrityViolationException dup) {
            // если у тебя реально есть уникальный индекс на (event_type, aggregate_id) — то вернём null
            return null;
        }
    }

}

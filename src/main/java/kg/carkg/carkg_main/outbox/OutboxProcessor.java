package kg.carkg.carkg_main.outbox;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import kg.carkg.carkg_main.modules.telegram.publisher.TelegramAdPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxProcessor {

    private final OutboxRepository repo;
    private final TelegramAdPublisher telegramAdPublisher;

    private final ObjectMapper om = new ObjectMapper();

    @Transactional
    public void processOne(Long id) {
        Instant now = Instant.now();
        Instant lockUntil = now.plus(30, ChronoUnit.SECONDS);

        int locked = repo.tryLock(id, now, lockUntil);
        if (locked == 0) return;

        OutboxMessage msg = repo.findById(id).orElse(null);
        if (msg == null) return;

        try {
            if ("AD_PUBLISHED".equals(msg.getEventType())) {
                JsonNode node = om.readTree(msg.getPayload());
                Long adId = node.get("adId").asLong();
                telegramAdPublisher.publishAdToChannel(adId);
            } else {
                log.warn("Unknown outbox eventType={}", msg.getEventType());
            }

            msg.setStatus(OutboxMessage.Status.SENT);
            msg.setLockedUntil(null);
            msg.setLastError(null);
            repo.save(msg);

        } catch (Exception e) {
            int attempts = msg.getAttempts() + 1;
            msg.setAttempts(attempts);
            msg.setStatus(OutboxMessage.Status.FAILED);
            msg.setLockedUntil(null);
            msg.setLastError(shortErr(e));

            long delaySec = switch (attempts) {
                case 1 -> 60;
                case 2 -> 120;
                case 3 -> 300;
                case 4 -> 600;
                default -> 1800;
            };
            msg.setNextAttemptAt(Instant.now().plusSeconds(delaySec));
            repo.save(msg);

            log.error("Outbox send failed id={} attempts={} nextAttemptInSec={}",
                    msg.getId(), attempts, delaySec, e);
        }
    }

    private String shortErr(Exception e) {
        String s = e.getClass().getSimpleName() + ": " + e.getMessage();
        if (s.length() > 2000) s = s.substring(0, 2000);
        return s;
    }
}

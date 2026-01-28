package kg.carkg.carkg_main.outbox;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OutboxDispatcher {

    private final OutboxRepository repo;
    private final OutboxProcessor processor;

    @Scheduled(fixedDelayString = "${outbox.poll-ms:2000}")
    public void tick() {
        Instant now = Instant.now();
        List<OutboxMessage> batch = repo.findReady(now, PageRequest.of(0, 25));
        for (OutboxMessage msg : batch) {
            processor.processOne(msg.getId()); // через Spring bean → @Transactional работает
        }
    }
}

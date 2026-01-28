package kg.carkg.carkg_main.outbox;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface OutboxRepository extends JpaRepository<OutboxMessage, Long> {

    @Query("""
        select o from OutboxMessage o
        where o.status in ('NEW','FAILED')
          and o.nextAttemptAt <= :now
          and (o.lockedUntil is null or o.lockedUntil < :now)
        order by o.createdAt asc
        """)
    List<OutboxMessage> findReady(@Param("now") Instant now, org.springframework.data.domain.Pageable pageable);

    @Modifying
    @Query("""
        update OutboxMessage o
           set o.status = 'PROCESSING',
               o.lockedUntil = :lockedUntil
         where o.id = :id
           and (o.lockedUntil is null or o.lockedUntil < :now)
        """)
    int tryLock(@Param("id") Long id,
                @Param("now") Instant now,
                @Param("lockedUntil") Instant lockedUntil);
}

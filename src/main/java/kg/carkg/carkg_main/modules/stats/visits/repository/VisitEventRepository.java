package kg.carkg.carkg_main.modules.stats.visits.repository;

import kg.carkg.carkg_main.modules.stats.visits.domain.entity.VisitEvent;
import kg.carkg.carkg_main.modules.stats.visits.domain.enums.VisitType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface VisitEventRepository extends JpaRepository<VisitEvent, Long> {

    @Query("""
        select count(distinct v.visitorId)
        from VisitEvent v
        where v.type = :type and v.createdAt >= :after
    """)
    long countUniqueVisitors(@Param("type") VisitType type, @Param("after") Instant after);

    @Query("""
        select v.dealerSlug as slug, count(distinct v.visitorId) as cnt
        from VisitEvent v
        where v.type = 'DEALER_PAGE'
          and v.dealerSlug is not null
          and v.createdAt >= :after
        group by v.dealerSlug
    """)
    List<DealerVisitAgg> countUniqueVisitorsByDealer(@Param("after") Instant after);

    interface DealerVisitAgg {
        String getSlug();
        long getCnt();
    }
}

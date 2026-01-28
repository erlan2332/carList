package kg.carkg.carkg_main.modules.wheels.repository;

import kg.carkg.carkg_main.modules.wheels.domain.entity.AdMedia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AdMediaRepository extends JpaRepository<AdMedia, Long> {

    List<AdMedia> findByAd_IdOrderBySortOrderAscIdAsc(Long adId);

    List<AdMedia> findByAd_IdInAndSortOrder(List<Long> adIds, Integer sortOrder);

    boolean existsByAd_Id(Long adId);

    @Query("select coalesce(max(m.sortOrder), -1) from AdMedia m where m.ad.id = :adId")
    int maxSortOrder(@Param("adId") Long adId);
}


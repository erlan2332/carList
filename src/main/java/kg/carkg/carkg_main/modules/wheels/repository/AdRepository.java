package kg.carkg.carkg_main.modules.wheels.repository;

import kg.carkg.carkg_main.modules.wheels.domain.entity.Ad;
import kg.carkg.carkg_main.modules.wheels.domain.enums.AdStatus;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AdRepository extends JpaRepository<Ad, Long>, JpaSpecificationExecutor<Ad> {
    boolean existsByCode(String code);
    Optional<Ad> findByCodeAndStatusIn(String code, Iterable<AdStatus> statuses);

    @Query("select a from Ad a join fetch a.dealer d where a.id = :id")
    Optional<Ad> findDetails(@Param("id") Long id);

    long countByStatus(AdStatus status);
    long countByDealerIdAndStatus(Long dealerId, AdStatus status);

    @Query("select count(a) from Ad a where a.status = 'PUBLISHED' and a.promoPrice is not null")
    long countPromoPublished();

    @Query("select count(a) from Ad a where a.dealer.id = :dealerId and a.status = 'PUBLISHED' and a.promoPrice is not null")
    long countPromoPublishedForDealer(@Param("dealerId") Long dealerId);

    // атомарные инкременты (быстро и безопасно)
    @Modifying
    @Query("update Ad a set a.viewsTotal = a.viewsTotal + 1 where a.id = :adId")
    void incViews(@Param("adId") Long adId);

    @Modifying
    @Query("update Ad a set a.contactClicksTotal = a.contactClicksTotal + 1 where a.id = :adId")
    void incContact(@Param("adId") Long adId);

    @Modifying
    @Query("update Ad a set a.favoritesTotal = a.favoritesTotal + 1 where a.id = :adId")
    void incFav(@Param("adId") Long adId);


    long countByStatusAndPromoStartedAtIsNotNull(AdStatus status);

    @Query("""
        select count(a)
        from Ad a
        where a.status = 'PUBLISHED' and a.dealer.slug = :slug
    """)
    long countPublishedByDealerSlug(String slug);

    @Query("""
    select count(a)
    from Ad a
    where a.status = 'PUBLISHED'
      and a.dealer.slug = :slug
      and a.promoPrice is not null
""")
    long countPromoPublishedByDealerSlug(String slug);

    Optional<Ad> findByIdAndOwner_IdAndDealer_Id(Long id, Long ownerId, Long dealerId);

}

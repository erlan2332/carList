package kg.carkg.carkg_main.modules.wheels.domain.entity;

import jakarta.persistence.*;
import kg.carkg.carkg_main.modules.dealers.domain.entity.Dealer;
import kg.carkg.carkg_main.modules.users.domain.entity.User;
import kg.carkg.carkg_main.modules.wheels.domain.enums.AdStatus;
import kg.carkg.carkg_main.modules.wheels.domain.enums.FuelType;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "ads", indexes = {
        @Index(name = "ix_ads_code", columnList = "code", unique = true),
        @Index(name = "ix_ads_dealer_status_created", columnList = "dealer_id,status,created_at"),
        @Index(name = "ix_ads_dealer_status_price", columnList = "dealer_id,status,price"),
        @Index(name = "ix_ads_brand_model", columnList = "brand,model")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Ad {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dealer_id", nullable = false)
    private Dealer dealer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_user_id", nullable = false)
    private User owner;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private FuelType fuelType;


    @Column(precision = 3, scale = 1)
    private BigDecimal engineVolume;

    private Long promoPrice;

    @Column(nullable = false)
    private long viewsTotal = 0;


    @Column(nullable = false)
    private long contactClicksTotal = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AdStatus status;

    @Column(length = 6, unique = true)
    private String code; // "000123" тоже валиден

    @Column(length = 80)
    private String brand;

    @Column(length = 80)
    private String model;

    private Integer year;
    private Long price;
    private Integer mileage;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false)
    private long favoritesTotal = 0;

    @Column(nullable = false)
    private boolean verifiedByDealer;

    private Instant promoStartedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    public void prePersist() {
        Instant now = Instant.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = Instant.now();
    }

}

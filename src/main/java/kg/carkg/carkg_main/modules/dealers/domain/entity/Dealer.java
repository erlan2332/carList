package kg.carkg.carkg_main.modules.dealers.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "dealers", indexes = {
        @Index(name = "ix_dealers_slug", columnList = "slug", unique = true),
        @Index(name = "ix_dealers_city", columnList = "city")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Dealer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 180)
    private String name;

    @Column(nullable = false, length = 180, unique = true)
    private String slug;

    @Column(nullable = false, length = 80)
    private String city;

    @Column(length = 255)
    private String address;

    @Column(length = 500)
    private String photoUrl;

    @Column(precision = 2, scale = 1)
    private java.math.BigDecimal rating;

    @Column(length = 120)
    private String phone;

    @Column(nullable = false)
    private boolean active = true;
}

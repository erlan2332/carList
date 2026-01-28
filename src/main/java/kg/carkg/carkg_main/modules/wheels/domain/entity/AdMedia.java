package kg.carkg.carkg_main.modules.wheels.domain.entity;

import jakarta.persistence.*;
import kg.carkg.carkg_main.modules.wheels.domain.enums.MediaType;
import lombok.*;

@Entity
@Table(name = "ad_media", indexes = @Index(name = "ix_ad_media_ad", columnList = "ad_id"))
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class AdMedia {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ad_id", nullable = false)
    private Ad ad;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private MediaType type;

    @Column(nullable = false, length = 500)
    private String url;

    private Integer sortOrder;
}

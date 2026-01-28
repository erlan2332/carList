package kg.carkg.carkg_main.modules.dealers.dto;

import kg.carkg.carkg_main.modules.wheels.dto.publicapi.AdCardDto;

import java.util.List;

public record DealerOverviewResponse(
        DealerCardHeader dealer,               // фото + рейтинг + имя
        DealerStatsDto stats,
        List<AdCardDto> promoAds
) {
    public record DealerCardHeader(
            Long id, String name, String slug, String city,
            String address, String phone,
            String photoUrl, java.math.BigDecimal rating
    ) {}
}

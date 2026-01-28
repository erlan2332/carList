package kg.carkg.carkg_main.modules.stats.dto;

import kg.carkg.carkg_main.modules.dealers.dto.DealerCardDto;
import kg.carkg.carkg_main.modules.wheels.dto.publicapi.AdCardDto;

public record HomeResponse(
        HomeStatsDto stats,
        java.util.List<AdCardDto> promoAds,     // “Акции”
        java.util.List<DealerCardDto> dealers   // карточки автосалонов
) {}
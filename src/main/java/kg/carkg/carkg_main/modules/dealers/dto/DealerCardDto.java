package kg.carkg.carkg_main.modules.dealers.dto;

import java.math.BigDecimal;

public record DealerCardDto(
        Long id,
        String name,
        String slug,
        String city,
        String photoUrl,
        BigDecimal rating,
        long carsCount,
        long visitorsToday
) {}
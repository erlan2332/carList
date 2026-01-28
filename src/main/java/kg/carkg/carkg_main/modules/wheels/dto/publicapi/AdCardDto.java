package kg.carkg.carkg_main.modules.wheels.dto.publicapi;

import kg.carkg.carkg_main.modules.wheels.domain.enums.FuelType;

public record AdCardDto(
        Long id,
        String code,
        String brand,
        String model,
        Integer year,
        Long price,
        Long promoPrice,
        Integer mileage,
        java.math.BigDecimal engineVolume,
        FuelType fuelType,
        boolean verifiedByDealer,
        String coverUrl,
        long viewsTotal,
        String dealerPhone
) {}


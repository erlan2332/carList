package kg.carkg.carkg_main.modules.wheels.dto.internal;

import kg.carkg.carkg_main.modules.wheels.domain.enums.FuelType;

import java.math.BigDecimal;

public record UpdateAdDraftRequest(
        String brand,
        String model,
        Integer year,
        Long price,
        Integer mileage,
        String description,
        Boolean verifiedByDealer,
        FuelType fuelType,
        BigDecimal engineVolume
) {}

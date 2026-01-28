package kg.carkg.carkg_main.modules.wheels.dto.internal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kg.carkg.carkg_main.modules.wheels.domain.enums.FuelType;

import java.math.BigDecimal;

public record AdWizardRequest(
        @NotNull Long dealerId,

        @NotBlank String phone,
        String whatsapp,

        String brand,
        String model,
        Integer year,
        Long price,
        Integer mileage,
        String description,
        Boolean verifiedByDealer,
        FuelType fuelType,
        BigDecimal engineVolume,

        // если true — в конце сделаем publish
        Boolean publish,

        // на будущее: если хочешь обновлять существующее объявление (draft)
        Long adId
) {}

package kg.carkg.carkg_main.modules.wheels.dto.internal;

import jakarta.validation.constraints.NotNull;

public record SetPromoByCodeRequest(
        Long promoPrice,
        @NotNull Boolean keepCurrentPrice
) {}

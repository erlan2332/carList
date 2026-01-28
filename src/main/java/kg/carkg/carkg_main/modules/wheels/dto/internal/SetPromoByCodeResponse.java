package kg.carkg.carkg_main.modules.wheels.dto.internal;

import java.time.Instant;

public record SetPromoByCodeResponse(
        Long adId,
        String code,
        Long price,
        Long promoPrice,
        Instant promoStartedAt
) {}

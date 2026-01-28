package kg.carkg.carkg_main.modules.wheels.dto.internal;

public record InternalAdByCodeDto(
        Long adId,
        String code,
        String brand,
        String model,
        Integer year,
        Long price,
        Long promoPrice
) {}

package kg.carkg.carkg_main.modules.wheels.dto.publicapi;

import kg.carkg.carkg_main.modules.wheels.domain.enums.FuelType;
import java.math.BigDecimal;
import java.util.List;

public record AdDetailsDto(
        Long id,
        String code,
        String brand,
        String model,
        Integer year,
        Long price,
        Long promoPrice,
        Integer mileage,
        BigDecimal engineVolume,
        FuelType fuelType,
        boolean verifiedByDealer,
        String description,
        long viewsTotal,
        long contactClicksTotal,
        long favoritesTotal,
        DealerShort dealer,

        // ✅ добавляем как в списке
        String coverUrl,

        // ✅ делаем поле media, которое фронт уже умеет читать
        List<String> media

) {
    public record DealerShort(
            String name,
            String slug,
            String city,
            String address,
            String phone,
            String photoUrl,
            java.math.BigDecimal rating
    ) {}
}

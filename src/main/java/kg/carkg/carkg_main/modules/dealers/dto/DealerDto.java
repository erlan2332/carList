package kg.carkg.carkg_main.modules.dealers.dto;

import java.math.BigDecimal;

public record DealerDto(
        Long id,
        String name,
        String slug,
        String city,
        String address,
        String phone,
        String photoUrl,
        BigDecimal rating
) {}

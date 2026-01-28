package kg.carkg.carkg_main.modules.stats.dto;

public record DealerCardStatsDto(
        Long id,
        String name,
        String slug,
        String city,
        long visitors,
        long cars,
        long promoCars
) {}
